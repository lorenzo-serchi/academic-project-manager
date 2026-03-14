/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

public class SortRules<E extends AbstractBaseEntity> {

  private final List<SortRule<E>> rules;

  private SortRules(@Nonnull Builder<E> builder) {
    rules = List.copyOf(builder.rules);
  }

  public static <E extends AbstractBaseEntity> @Nonnull Builder<E> newBuilder() {
    return new Builder<>();
  }

  public static <E extends AbstractBaseEntity> @Nonnull Builder<E> newBuilder(
      @Nonnull SortRules<E> other) {
    final Builder<E> builder = newBuilder();
    builder.rules(other);
    return builder;
  }

  public @Nonnull List<SortRule<E>> asList() {
    return rules;
  }

  public static final class Builder<E extends AbstractBaseEntity> {

    private final List<SortRule<E>> rules = new ArrayList<>();

    private Builder() {}

    public Builder<E> rule(@Nonnull SortRule<E> rule) {
      this.rules.add(rule);
      return this;
    }

    public Builder<E> rules(@Nonnull SortRules<E> rules) {
      this.rules.addAll(rules.rules);
      return this;
    }

    public @Nonnull SortRules<E> build() {
      return new SortRules<>(this);
    }
  }
}
