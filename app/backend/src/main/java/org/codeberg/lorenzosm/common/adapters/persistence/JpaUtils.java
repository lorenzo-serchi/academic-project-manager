/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

public interface JpaUtils {

  @Nonnull
  Expression<String> truncateWithEllipsis(
      @Nonnull Expression<String> text, @Nullable Integer cutoff, @Nonnull CriteriaBuilder cb);

  @Nonnull
  String getSubstringPattern(@Nonnull String substring, char escapeChar, boolean lowercase);

  @Nonnull
  Expression<Double> getTextSearchQueryRelevance(
      @Nonnull Path<?> searchColumn, @Nonnull String textSearchQuery, @Nonnull CriteriaBuilder cb);

  @Nonnull
  Predicate getTextSearchPredicate(
      @Nonnull Path<?> searchColumn, @Nonnull String textSearchQuery, @Nonnull CriteriaBuilder cb);

  @Nonnull
  Expression<String> highlightMatchingText(
      @Nonnull Path<String> target,
      @Nonnull String textSearchQuery,
      int words,
      @Nonnull CriteriaBuilder cb);
}
