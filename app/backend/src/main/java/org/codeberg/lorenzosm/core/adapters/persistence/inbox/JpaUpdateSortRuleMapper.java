/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.inbox;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.order.JpaSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateCursor;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSortRule;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateSortRule.UpdateSortField;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update_;

@Dependent
public class JpaUpdateSortRuleMapper extends JpaBaseSortRuleMapper<Update, UpdateCursor> {

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<Update> fieldSortRule, @Nonnull Root<Update> update) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof UpdateSortField updateSortField) {
      return switch (updateSortField) {
        case CREATED_AT -> update.get(Update_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Update> sortRule,
      @Nonnull Root<Update> update,
      @Nonnull UpdateCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof
        UpdateSortRule(UpdateSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case CREATED_AT ->
            JpaSortRule.of(update.get(Update_.createdAt), cursor.getCreatedAt(), sortDirection, cb);
      };
    } else {
      return null;
    }
  }
}
