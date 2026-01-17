/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.assignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSortRule.AssignmentSortField;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress_;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore_;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;

@Dependent
public class JpaAssignmentSortRuleMapper extends JpaBaseSortRuleMapper<Assignment> {

  @Override
  protected @Nonnull Expression<?> getSortTarget(
      @Nonnull SingletonSortRule<Assignment> singletonSortRule,
      @Nonnull Root<Assignment> assignment) {
    final SortField sortField = singletonSortRule.sortField();
    if (sortField instanceof AssignmentSortField assignmentSortField) {
      return switch (assignmentSortField) {
        case PROGRESS -> assignment.get(Assignment_.progress).get(AssignmentProgress_.percentage);
        case ASSIGNED_AT -> assignment.get(Assignment_.createdAt);
        // FIXME: honors column has no stable order
        case SCORE -> assignment.get(Assignment_.score).get(AssignmentScore_.value);
        case TASK_TITLE ->
            assignment.join(Assignment_.task).get(Task_.title).get(TaskTitle_.titleText);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }
}
