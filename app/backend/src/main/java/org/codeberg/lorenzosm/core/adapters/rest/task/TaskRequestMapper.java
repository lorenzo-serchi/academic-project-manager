/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task;

import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.labelIdIn;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.spaceOfTaskHasIdIn;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskArchivedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskAssignedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskDraftedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskMatchesTextSearchQuery;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskPublishedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskTitleContains;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.AddLabelToTaskRequest;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.CreateTaskRequest;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.GetTaskRequest;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.ListTasksRequest;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.TaskSortRuleDto.TaskSortFieldDto;
import org.codeberg.lorenzosm.core.application.dto.task.in.AddLabelToTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.GetTaskQuery;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSortRule;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSortRule.TaskSortField;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelNotFoundException;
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

  private final PaginationRequestMapper<Task, TaskCursor> paginationRequestMapper;
  private final IdMapper idMapper;
  private final SortRuleMapper sortRuleMapper;

  TaskRequestMapper(
      @Nonnull PaginationRequestMapper<Task, TaskCursor> paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull SortRuleMapper sortRuleMapper) {
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.sortRuleMapper = sortRuleMapper;
  }

  @Nonnull
  CreateTaskCommand toCommand(@Nonnull CreateTaskRequest request, @Nonnull UserId userId) {
    final SpaceId spaceId =
        idMapper.toDomainThrowingOnInvalid(
            request.spaceId(), SpaceId::of, SpaceNotFoundException::new);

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
  AddLabelToTaskCommand toCommand(
      @Nonnull AddLabelToTaskRequest request, @Nonnull String taskIdString) {
    final TaskId taskId =
        idMapper.toDomainThrowingOnInvalid(taskIdString, TaskId::of, TaskNotFoundException::new);
    final LabelId labelId =
        idMapper.toDomainThrowingOnInvalid(
            request.labelId(), LabelId::of, LabelNotFoundException::new);
    return new AddLabelToTaskCommand(taskId, labelId);
  }

  @Nonnull
  GetTaskQuery toQuery(@Nonnull GetTaskRequest request, @Nonnull LoggedUser subject) {
    final TaskId taskId =
        idMapper.toDomainThrowingOnInvalid(
            request.taskId(), TaskId::of, TaskNotFoundException::new);
    return new GetTaskQuery(taskId, request.includeAssignment(), subject.getId());
  }

  @Nonnull
  Query<Task, TaskCursor> toQuery(@Nonnull ListTasksRequest request) {
    final var query =
        Query.newBuilder(
            paginationRequestMapper.toQuery(request.paginationRequest(), TaskCursor.class));

    // map search query
    if (request.textSearchQuery() != null) {
      query
          .textSearchQuery(request.textSearchQuery())
          .filter(taskMatchesTextSearchQuery(request.textSearchQuery()))
          .sortBy(new TextSearchRelevanceSortRule<>(request.textSearchQuery(), SortDirection.DESC));
    }

    // map filters
    final SpecificationBuilder<Task> filters = SpecificationBuilder.newBuilder();

    if (!request.spaceIds().isEmpty()) {
      final Set<SpaceId> spaceIds =
          idMapper.toDomainSkippingInvalid(request.spaceIds(), SpaceId::of);
      filters.and(spaceOfTaskHasIdIn(spaceIds));
    }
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

    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRules<Task> sortRules =
          sortRuleMapper.toDomain(request.sortRules(), TaskSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return query.build();
  }

  private @Nonnull FieldSortRule<Task> mapSortRule(
      @Nonnull TaskSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final TaskSortField taskSortField =
        switch (sortFieldDto) {
          case MODIFIED_AT -> TaskSortField.MODIFIED_AT;
          case TITLE -> TaskSortField.TITLE;
        };
    return new TaskSortRule(taskSortField, sortDirection);
  }
}
