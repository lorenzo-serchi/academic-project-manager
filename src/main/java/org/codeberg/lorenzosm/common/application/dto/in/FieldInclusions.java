/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.common.domain.model.EntityField;

public class FieldInclusions<E extends AbstractBaseEntity> {

  private final Set<EntityField<E>> fields;

  private FieldInclusions(@Nonnull Builder<E> builder) {
    fields = builder.fields;
  }

  public static <E extends AbstractBaseEntity> Builder<E> newBuilder() {
    return new Builder<E>();
  }

  public static <E extends AbstractBaseEntity> FieldInclusions<E> of(
      @Nonnull Set<? extends EntityField<E>> fields) {
    return new Builder<E>().fields(fields).build();
  }

  public static <E extends AbstractBaseEntity> FieldInclusions<E> emptyInclusions() {
    return new Builder<E>().build();
  }

  public boolean includes(@Nonnull EntityField<E> field){
    return fields.contains(field);
  }

  public static final class Builder<E extends AbstractBaseEntity> {

    private final Set<EntityField<E>> fields = new HashSet<>();

    private Builder() {}

    public Builder<E> fields(@Nonnull Set<? extends EntityField<E>> fields) {
      this.fields.addAll(fields);
      return this;
    }

    public Builder<E> field(@Nonnull EntityField<E> field) {
      Objects.requireNonNull(field);
      this.fields.add(field);
      return this;
    }

    public FieldInclusions<E> build() {
      return new FieldInclusions<E>(this);
    }
  }
}
