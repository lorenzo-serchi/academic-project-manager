/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.label;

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
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelCursor;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSortRule;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelSortRule.LabelSortField;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName_;
import org.codeberg.lorenzosm.core.domain.model.label.Label_;

@Dependent
public class JpaLabelSortRuleMapper extends JpaBaseSortRuleMapper<Label, LabelCursor> {

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<Label> fieldSortRule, @Nonnull Root<Label> label) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof LabelSortField labelSortField) {
      return switch (labelSortField) {
        case NAME -> label.get(Label_.name);
        case CREATED_AT -> label.get(Label_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Label> sortRule,
      @Nonnull Root<Label> label,
      @Nonnull LabelCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof LabelSortRule(LabelSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case NAME ->
            JpaSortRule.of(
                label.get(Label_.name).get(LabelName_.nameText),
                cursor.getName(),
                sortDirection,
                cb);
        case CREATED_AT ->
            JpaSortRule.of(label.get(Label_.createdAt), cursor.getCreatedAt(), sortDirection, cb);
      };
    } else {
      return null;
    }
  }
}
