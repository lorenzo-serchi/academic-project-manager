/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task;

import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.labelIdIn;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskArchivedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskAssignedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskDraftedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskPublishedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskTitleContains;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.CreateTaskRequest;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.GetTaskRequest;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.ListTasksRequest;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.GetTaskQuery;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskStatement;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
class TaskRequestMapper {

  private final PaginationRequestMapper paginationRequestMapper;
  private final IdMapper idMapper;
  private final SortRuleMapper sortRuleMapper;

  TaskRequestMapper(
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull SortRuleMapper sortRuleMapper) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.sortRuleMapper = sortRuleMapper;
  }

  @Nonnull
  CreateTaskCommand toCommand(@Nonnull CreateTaskRequest request, @Nonnull UserId userId) {
    final SpaceId spaceId;
    try {
      spaceId = SpaceId.of(request.spaceId());
    } catch (InvalidEntityIdException e) {
      throw new SpaceNotFoundException(request.spaceId());
    }

    final Set<LabelId> labelIds = idMapper.toDomainSkippingInvalid(request.labelIds(), LabelId::of);

    return CreateTaskCommand.newBuilder()
        .spaceId(spaceId)
        .title(TaskTitle.of(request.title()))
        .statement(TaskStatement.of(request.statement()))
        .drafted(request.drafted())
        .labelIds(labelIds)
        .creatorUserId(userId)
        .build();
  }

  @Nonnull
  GetTaskQuery toQuery(@Nonnull GetTaskRequest request) {
    final TaskId taskId;
    try {
      taskId = TaskId.of(request.taskId());
    } catch (InvalidEntityIdException e) {
      throw new TaskNotFoundException(request.taskId());
    }

    return new GetTaskQuery(taskId);
  }

  @Nonnull
  Query<Task> toQuery(@Nonnull ListTasksRequest request) {
    final SpecificationBuilder<Task> filters = SpecificationBuilder.newBuilder();

    if (request.titleContains() != null) {
      filters.and(taskTitleContains(request.titleContains()));
    }

    if (request.drafted() != null) {
      filters.and(taskDraftedStatusIs(request.drafted()));
    }

    if (request.assigned() != null) {
      filters.and(taskAssignedStatusIs(request.assigned()));
    }

    if (request.archived() != null) {
      filters.and(taskArchivedStatusIs(request.archived()));
    }

    if (request.published() != null) {
      filters.and(taskPublishedStatusIs(request.published()));
    }

    if (!request.labelIds().isEmpty()) {
      final Set<LabelId> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelId::of);
      filters.and(labelIdIn(labelIds));
    }

    // TODO: sorting

    return Query.<Task>newBuilder()
        .filter(filters.build())
        .pagination(paginationRequestMapper.toQuery(request.paginationRequest()))
        .build();
  }
}
