/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Subquery;
import jakarta.transaction.TransactionScoped;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.locking.JpaLockModeMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.SearchVector;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.SearchVector_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.DefaultTreeNodePath;

@TransactionScoped
public class PostgresJpaUtils extends JpaBaseUtils implements JpaUtils {

  @Inject
  public PostgresJpaUtils(@Nonnull EntityManager em, @Nonnull JpaLockModeMapper lockModeMapper) {
    super(em, lockModeMapper);
  }

  @Override
  public @Nonnull Expression<Double> textSearchQueryRelevance(
      @Nonnull Path<SearchVector> searchVector, @Nonnull String textSearchQuery) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.function(
        "ts_rank_cd",
        Double.class,
        searchVector.get(SearchVector_.value),
        websearchToTsQuery(textSearchQuery, cb));
  }

  @Override
  public @Nonnull Predicate matchTextSearchQuery(
      @Nonnull Path<SearchVector> searchVector, @Nonnull String textSearchQuery) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.isTrue(
        cb.function(
            "sql",
            Boolean.class,
            cb.literal("? @@ ?"),
            searchVector.get(SearchVector_.value),
            websearchToTsQuery(textSearchQuery, cb)));
  }

  @Override
  public @Nonnull Expression<Double> trigramSimilarity(
      @Nonnull Path<String> indexedColumn, @Nonnull String query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.function("similarity", Double.class, indexedColumn, cb.literal(query));
  }

  @Override
  public @Nonnull Expression<String> highlightMatchingText(
      @Nonnull Expression<String> target,
      @Nonnull String textSearchQuery,
      @Nonnull HeadlineOptions options) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final String optionsString =
        "MaxWords="
            + options.maxWords()
            + " MinWords="
            + options.minWords()
            + " ShortWord="
            + options.shortWord()
            + " HighlightAll="
            + options.highlightAll()
            + " MaxFragments="
            + options.maxFragments();
    return cb.function(
        "ts_headline",
        String.class,
        target,
        websearchToTsQuery(textSearchQuery, cb),
        cb.literal(optionsString));
  }

  @Override
  public @Nonnull Predicate isDescendantOfOrEqualTo(
      @Nonnull Path<DefaultTreeNodePath> target, @Nonnull Path<DefaultTreeNodePath> ancestor) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.isTrue(cb.function("sql", Boolean.class, cb.literal("? @> ?"), target, ancestor));
  }

  @Override
  public @Nonnull Predicate isAncestorOfOrEqualTo(
      @Nonnull Path<DefaultTreeNodePath> target, @Nonnull Path<DefaultTreeNodePath> descendant) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.isTrue(cb.function("sql", Boolean.class, cb.literal("? @> ?"), target, descendant));
  }

  @Override
  public @Nonnull Predicate isDescendantOfOrEqualToAny(
      @Nonnull Path<DefaultTreeNodePath> target, @Nonnull Subquery<DefaultTreeNodePath> ancestors) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.isTrue(
        cb.function("sql", Boolean.class, cb.literal("? <@ ?"), target, cb.any(ancestors)));
  }

  @Override
  public @Nonnull Predicate isDescendantOf(
      @Nonnull Path<DefaultTreeNodePath> target,
      @Nonnull Expression<DefaultTreeNodePath> ancestor) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.and(
        cb.isTrue(cb.function("sql", Boolean.class, cb.literal("? <@ ?"), target, ancestor)),
        cb.greaterThan(nLevel(target), nLevel(ancestor)));
  }

  @Override
  public @Nonnull Predicate isAncestorOfOrEqualToAny(
      @Nonnull Path<DefaultTreeNodePath> target,
      @Nonnull Subquery<DefaultTreeNodePath> descendants) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.isTrue(
        cb.function("sql", Boolean.class, cb.literal("? @> ?"), target, cb.any(descendants)));
  }

  @Override
  public @Nonnull Predicate isAncestorOf(
      @Nonnull Path<DefaultTreeNodePath> target,
      @Nonnull Expression<DefaultTreeNodePath> descendant) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.and(
        cb.isTrue(cb.function("sql", Boolean.class, cb.literal("? @> ?"), target, descendant)),
        cb.lessThan(nLevel(target), nLevel(descendant)));
  }

  // see https://www.postgresql.org/docs/current/ltree.html#LTREE-OPS-FUNCS
  private @Nonnull Expression<Integer> nLevel(@Nonnull Expression<DefaultTreeNodePath> path) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    return cb.function("sql", Integer.class, cb.literal("nlevel(?)"), path);
  }

  // FIXME [security] ensure this this is safe from injection
  private @Nonnull Expression<?> websearchToTsQuery(
      @Nonnull String textSearchQuery, @Nonnull CriteriaBuilder cb) {
    return cb.function("websearch_to_tsquery", Object.class, cb.literal(textSearchQuery));
  }
}
