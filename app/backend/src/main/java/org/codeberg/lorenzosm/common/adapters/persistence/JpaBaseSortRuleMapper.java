/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.order.JpaSortRule;
import org.codeberg.lorenzosm.common.adapters.persistence.order.JpaSortRules;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination.CursorDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;

public abstract class JpaBaseSortRuleMapper<E extends AbstractBaseEntity, C extends BaseCursor<E>> {

  public @Nonnull JpaSortRules toJpaSortRules(
      @Nonnull C cursor,
      @Nonnull CursorDirection cursorDirection,
      @Nullable SortRules<E> sortRules,
      @Nonnull Root<E> entity,
      @Nonnull CriteriaBuilder cb) {
    final var jpaSortRules = JpaSortRules.newBuilder(cb);
    if (sortRules != null) {
      for (SortRule<E> sortRule : sortRules.asList()) {
        final JpaSortRule<?> order = toOrder(sortRule, entity, cursor, cb);
        if (order != null) {
          jpaSortRules.orderBy(order);
        }
      }
    }
    // this guarantees a stable order regardless of other sort rules
    jpaSortRules.orderBy(
        JpaSortRule.of(entity.get(AbstractBaseEntity_.id), cursor.getId(), SortDirection.ASC, cb));
    if (cursorDirection == CursorDirection.PREV) {
      jpaSortRules.reverse();
    }
    return jpaSortRules.build();
  }

  protected abstract @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<E> fieldSortRule, @Nonnull Root<E> entity);

  protected @Nullable Expression<?> mapRelevance(
      @Nonnull TextSearchRelevanceSortRule<E> textSearchRelevanceSortRule,
      @Nonnull Root<E> entity,
      @Nonnull CriteriaBuilder cb) {
    // don't force subclasses to implement it
    return null;
  }

  protected abstract @Nullable JpaSortRule<?>
      toOrder(
          @Nonnull SortRule<E> sortRule,
          @Nonnull Root<E> entity,
          @Nonnull C cursor,
          @Nonnull CriteriaBuilder cb);
}
