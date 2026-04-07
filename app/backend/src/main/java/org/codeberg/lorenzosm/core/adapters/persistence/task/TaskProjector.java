/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Selection;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.adapters.persistence.task.JpaTaskRepository.TaskEntityDtoPartial;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskStatement_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;

@Dependent
public class TaskProjector {

  private final JpaUtils jpaUtils;

  public TaskProjector(@Nonnull JpaUtils jpaUtils) {
    this.jpaUtils = jpaUtils;
  }

  /** Selects basic fields of a task. Joins on assignment to fetch the assignment DB id. */
  @Nonnull
  public Selection<TaskEntityDtoPartial> project(
      @Nonnull From<?, Task> task,
      int statementSummaryHeadlineMaxWords,
      int statementSummaryCutoff,
      @Nullable String textSearchQuery,
      @Nonnull CriteriaBuilder cb) {
    return cb.construct(
        TaskEntityDtoPartial.class,
        task.get(AbstractBaseEntity_.id),
        task.get(Task_.taskId),
        task.get(Task_.title),
        textSearchQuery != null
            ? jpaUtils.highlightMatchingText(
                task.get(Task_.statement).get(TaskStatement_.statementText),
                textSearchQuery,
                statementSummaryHeadlineMaxWords,
                cb)
            : jpaUtils.truncateWithEllipsis(
                task.get(Task_.statement).get(TaskStatement_.statementText),
                statementSummaryCutoff,
                cb),
        task.get(Task_.drafted),
        task.get(Task_.createdAt),
        task.get(Task_.modifiedAt),
        // FIXME: [performance] this defeats the purpose of fetching the task in parts. Need
        // the DB id of the assignment to fetch the assignments themselves though...
        task.join(Task_.assignment, JoinType.LEFT).get(AbstractBaseEntity_.id),
        task.join(Task_.space).get(Space_.spaceId),
        task.join(Task_.space).get(Space_.name),
        textSearchQuery != null
            ? jpaUtils.getTextSearchQueryRelevance(
                task.get(Task_.searchVector), textSearchQuery, cb)
            : cb.nullLiteral(Double.class));
  }
}
