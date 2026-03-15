/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.adapters.persistence.order.JpaSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSortRule;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSortRule.TaskSortField;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;

@Dependent
public class JpaTaskSortRuleMapper extends JpaBaseSortRuleMapper<Task, TaskCursor> {

  private final JpaUtils jpaUtils;

  public JpaTaskSortRuleMapper(@Nonnull JpaUtils jpaUtils) {
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<Task> fieldSortRule, @Nonnull Root<Task> task) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof TaskSortField taskSortField) {
      return switch (taskSortField) {
        // TODO: [test] how nulls are handled
        case MODIFIED_AT -> task.get(Task_.modifiedAt);
        case TITLE -> task.get(Task_.title).get(TaskTitle_.titleText);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Task> sortRule,
      @Nonnull Root<Task> task,
      @Nonnull TaskCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return switch (sortRule) {
      case TaskSortRule(TaskSortField sortField, SortRule.SortDirection sortDirection) ->
          switch (sortField) {
            case MODIFIED_AT ->
                JpaSortRule.of(
                    task.get(Task_.modifiedAt), cursor.getModifiedAt(), sortDirection, cb);
            case TITLE ->
                JpaSortRule.of(
                    task.get(Task_.title).get(TaskTitle_.titleText),
                    cursor.getTitle(),
                    sortDirection,
                    cb);
          };
      case SortRule.TextSearchRelevanceSortRule<Task> searchRelevanceSortRule ->
          JpaSortRule.of(
              jpaUtils.getTextSearchQueryRelevance(
                  task.get(Task_.searchVector), searchRelevanceSortRule.textSearchQuery(), cb),
              cursor.getRelevance(),
              searchRelevanceSortRule.sortDirection(),
              cb);
      default -> null;
    };
  }
}
