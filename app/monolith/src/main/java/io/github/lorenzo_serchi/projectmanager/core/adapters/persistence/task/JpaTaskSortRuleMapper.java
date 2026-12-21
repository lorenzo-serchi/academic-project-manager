/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRule;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task_;

@Dependent
public class JpaTaskSortRuleMapper extends JpaAbstractSortRuleMapper<Task, TaskCursor> {

  private final JpaUtils jpaUtils;

  public JpaTaskSortRuleMapper(@Nonnull JpaUtils jpaUtils, @Nonnull EntityManager em) {
    super(em);
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Task> task,
      @Nonnull TaskCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    return switch (sortRule) {
      case TaskSortRule taskSortRule ->
          switch (taskSortRule.sortField()) {
            case MODIFIED_AT ->
                JpaSortRule.of(
                    task.get(Task_.modifiedAt), cursor.getModifiedAt(), taskSortRule, cb);
            case TITLE ->
                JpaSortRule.of(
                    task.get(Task_.title).get(TaskTitle_.titleText),
                    cursor.getTitle(),
                    taskSortRule,
                    cb);
            case PENDING_REQUESTS ->
                JpaSortRule.of(
                    task.get(Task_.pendingRequestsCount),
                    cursor.getPendingRequestsCount(),
                    taskSortRule,
                    cb);
          };
      case TextSearchRelevanceSortRule searchRelevanceSortRule ->
          JpaSortRule.ofSimilarity(
              jpaUtils.textSearchQueryRelevance(
                  task.get(Task_.searchVector), searchRelevanceSortRule.textSearchQuery()),
              cursor.getTextSearchRelevance(),
              searchRelevanceSortRule,
              cb);
      default -> throw new IllegalStateException("Unexpected value: " + sortRule);
    };
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Task> task, @Nonnull TaskCursor cursor, @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(task.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
