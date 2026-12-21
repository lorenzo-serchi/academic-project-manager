/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.util.Dag;

/**
 * Utility class to track the progress of fetching optional fields.
 *
 * <p>A partial ordering can be set during construction for the optional fields.
 */
public final class OptionalFieldsJob<F extends ListOptionalField> {

  private final Set<F> handledOptionalFields;
  private final Dag<F> missingOptionalFields;

  private OptionalFieldsJob(@Nonnull Builder<F> builder) {
    handledOptionalFields = builder.handledOptionalFields;
    missingOptionalFields = builder.missingOptionalFields;
  }

  public static <F extends ListOptionalField> @Nonnull OptionalFieldsJob<F> of(
      @Nonnull Set<F> optionalFields) {
    return new Builder<>(optionalFields).build();
  }

  public static <E extends BaseEntity<?>, F extends ListOptionalField, Q extends ListQuery<E, F, ?>>
      @Nonnull Builder<F> from(@Nonnull Q query) {
    return new Builder<>(query.fieldsToInclude());
  }

  public static <F extends ListOptionalField> @Nonnull Builder<F> from(
      @Nonnull Set<F> optionalFields) {
    return new Builder<>(optionalFields);
  }

  public void setHandled(@Nonnull F field) {
    if (handledOptionalFields.contains(field)) {
      throw new IllegalStateException("Optional field " + field + " has already been handled");
    }
    handledOptionalFields.add(field);
    missingOptionalFields.remove(field);
  }

  /**
   * Returns a Topological ordering of the missing optional fields.
   *
   * @see Builder#setPrecedence(ListOptionalField, ListOptionalField) setPreference(F, F)
   */
  public @Nonnull List<F> getMissing() {
    return missingOptionalFields.getTopologicalOrder();
  }

  public boolean isMissing(@Nonnull F field) {
    return missingOptionalFields.contains(field);
  }

  public static final class Builder<F extends ListOptionalField> {

    private final Set<F> handledOptionalFields;
    private final Dag<F> missingOptionalFields;

    private Builder(@Nonnull Set<F> optionalFields) {
      this.handledOptionalFields = new HashSet<>();
      this.missingOptionalFields = Dag.fromNodes(optionalFields);
    }

    /**
     * Impose that the {@code first} optional field will come before the {@code second} one when
     * listing missing optional fields.
     *
     * @see #getMissing()
     */
    public Builder<F> setPrecedence(@Nonnull F first, @Nonnull F second) {
      if (missingOptionalFields.contains(first) && missingOptionalFields.contains(second)) {
        missingOptionalFields.addEdge(first, second);
      }
      return this;
    }

    public @Nonnull OptionalFieldsJob<F> build() {
      return new OptionalFieldsJob<>(this);
    }
  }
}
