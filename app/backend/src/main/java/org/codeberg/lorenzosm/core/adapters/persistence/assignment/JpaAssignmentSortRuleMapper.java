/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.assignment;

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
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentCursor;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSortRule;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSortRule.AssignmentSortField;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress_;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore_;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;

@Dependent
public class JpaAssignmentSortRuleMapper
    extends JpaBaseSortRuleMapper<Assignment, AssignmentCursor> {

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<Assignment> fieldSortRule, @Nonnull Root<Assignment> assignment) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof AssignmentSortField assignmentSortField) {
      return switch (assignmentSortField) {
        case PROGRESS -> assignment.get(Assignment_.progress).get(AssignmentProgress_.percentage);
        case ASSIGNED_AT -> assignment.get(Assignment_.createdAt);
        case LAST_ACTIVE_AT -> assignment.get(Assignment_.lastActiveAt);
        // FIXME: honors column has no stable order
        case SCORE -> assignment.get(Assignment_.score).get(AssignmentScore_.value);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Assignment> sortRule,
      @Nonnull Root<Assignment> assignment,
      @Nonnull AssignmentCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof
        AssignmentSortRule(AssignmentSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case PROGRESS ->
            JpaSortRule.of(
                assignment.get(Assignment_.progress).get(AssignmentProgress_.percentage),
                cursor.getProgressPercentage(),
                sortDirection,
                cb);
        case ASSIGNED_AT ->
            JpaSortRule.of(
                assignment.get(Assignment_.createdAt), cursor.getAssignedAt(), sortDirection, cb);
        case LAST_ACTIVE_AT ->
          JpaSortRule.of(
              assignment.get(Assignment_.lastActiveAt), cursor.getLastActiveAt(), sortDirection, cb);
        case SCORE ->
            JpaSortRule.of(
                assignment.get(Assignment_.score).get(AssignmentScore_.value),
                cursor.getScoreValue(),
                sortDirection,
                cb);
      };
    } else {
      return null;
    }
  }
}
