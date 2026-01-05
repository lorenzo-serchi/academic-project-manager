/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSortRule.TaskSortField;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;

@Dependent
public class JpaTaskSortRuleMapper extends JpaBaseSortRuleMapper<Task> {

  @Override
  protected @Nonnull Expression<?> getSortTarget(
      @Nonnull SingletonSortRule<Task> singletonSortRule,
      @Nonnull Root<Task> task) {
    final SortField sortField = singletonSortRule.sortField();
    if (sortField instanceof TaskSortField taskSortField) {
      return switch (taskSortField) {
        // TODO: [test] how nulls are handled
        case PROGRESS -> task.join(Task_.assignment, JoinType.LEFT).get(Assignment_.progress);
        case MODIFIED_AT -> task.get(Task_.modifiedAt);
        case ASSIGNED_AT -> task.join(Task_.assignment, JoinType.LEFT).get(Assignment_.createdAt);
        case TITLE -> task.get(Task_.title).get(TaskTitle_.titleText);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }
}
