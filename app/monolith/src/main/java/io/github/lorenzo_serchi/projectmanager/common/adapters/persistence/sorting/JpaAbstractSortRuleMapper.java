/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;

public abstract class JpaAbstractSortRuleMapper<E extends BaseEntity<?>, C extends BaseCursor<?>> {

  protected final EntityManager em;

  protected JpaAbstractSortRuleMapper(@Nonnull EntityManager em) {
    this.em = em;
  }

  public @Nonnull JpaSortRules toJpaSortRules(
      @Nonnull C cursor,
      @Nonnull CursorDirection cursorDirection,
      @Nullable List<? extends SortRule> sortRules,
      @Nonnull From<?, E> entity,
      @Nonnull JpaContext ctx) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final JpaSortRules.Builder jpaSortRules = JpaSortRules.newBuilder(cb);
    if (sortRules != null) {
      for (SortRule sortRule : sortRules) {
        jpaSortRules.orderBy(toJpaSortRule(sortRule, entity, cursor, cb, ctx));
      }
    }
    // this guarantees a stable order regardless of other sort rules
    jpaSortRules.orderBy(getIdSortRule(entity, cursor, cb));
    if (cursorDirection == CursorDirection.PREV) {
      jpaSortRules.reverse();
    }
    return jpaSortRules.build();
  }

  protected abstract @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, E> entity,
      @Nonnull C cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx);

  protected abstract @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, E> entity, @Nonnull C cursor, @Nonnull CriteriaBuilder cb);
}
