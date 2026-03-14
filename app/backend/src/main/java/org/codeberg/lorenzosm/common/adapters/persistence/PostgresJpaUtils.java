/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

@Dependent
public class PostgresJpaUtils extends AbstractJpaUtils implements JpaUtils {

  @Override
  public @Nonnull Expression<Double> getTextSearchQueryRelevance(
      @Nonnull Path<?> searchColumn, @Nonnull String textSearchQuery, @Nonnull CriteriaBuilder cb) {
    return cb.function(
        "ts_rank_cd", Double.class, searchColumn, websearchToTsQuery(textSearchQuery, cb));
  }

  @Override
  public @Nonnull Predicate getTextSearchPredicate(
      @Nonnull Path<?> searchColumn, @Nonnull String textSearchQuery, @Nonnull CriteriaBuilder cb) {
    return cb.isTrue(
        cb.function(
            "sql",
            Boolean.class,
            cb.literal("? @@ ?"),
            searchColumn,
            websearchToTsQuery(textSearchQuery, cb)));
  }

  @Override
  public @Nonnull Expression<String> highlightMatchingText(
      @Nonnull Path<String> target,
      @Nonnull String textSearchQuery,
      int words,
      @Nonnull CriteriaBuilder cb) {
    return cb.function(
        "ts_headline",
        String.class,
        target,
        websearchToTsQuery(textSearchQuery, cb),
        cb.literal("MaxWords=" + words + " MaxFragments=" + 5));
  }

  private @Nonnull Expression<?> websearchToTsQuery(
      @Nonnull String textSearchQuery, @Nonnull CriteriaBuilder cb) {
    return cb.function("websearch_to_tsquery", Object.class, cb.literal(textSearchQuery));
  }
}
