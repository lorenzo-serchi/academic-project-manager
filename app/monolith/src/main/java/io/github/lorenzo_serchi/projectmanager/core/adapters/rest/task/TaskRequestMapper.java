/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.spaceOfTaskHasIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskArchivedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskAssignedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskDraftedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskHasLabelInHierarchyOfLabelWithIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskMatchesTextSearchQuery;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskPublishedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskRequestedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskTitleContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.userIsCreatorOfTheTask;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions.RestException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.TextSearchRelevanceSortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.LabelRequestMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.command.TaskCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskSortRuleDto.TaskSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskSortRule.TaskSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskStatusDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class TaskRequestMapper {

  private final LabelRequestMapper labelRequestMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final IdMapper idMapper;
  private final JsonPatchUtil jsonPatchUtil;
  private final SortRuleMapper sortRuleMapper;

  TaskRequestMapper(
      @Nonnull LabelRequestMapper labelRequestMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil,
      @Nonnull SortRuleMapper sortRuleMapper) {
    this.labelRequestMapper = labelRequestMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.jsonPatchUtil = jsonPatchUtil;
    this.sortRuleMapper = sortRuleMapper;
  }

  @Nonnull
  TaskCreationCommand toCreationCommand(
      @Nonnull TaskCreationRequest request, @Nonnull UserIdExt userId) {
    final SpaceIdExt spaceId =
        idMapper.toDomainThrowingOnInvalid(
            request.spaceId(), SpaceIdExt::of, SpaceException::ofNotFound);

    final Set<LabelIdExt> labelIds =
        idMapper.toDomainSkippingInvalid(request.labelIds(), LabelIdExt::of);

    return TaskCreationCommand.newBuilder()
        .spaceId(spaceId)
        .title(TaskTitle.of(request.title()))
        .statement(TaskStatement.of(request.statement()))
        .drafted(request.drafted())
        .labelIds(labelIds)
        .creatorUserId(userId)
        .build();
  }

  @Nonnull
  TaskUpdateCommand toUpdateCommand(@Nonnull TaskDto currentTask, @Nonnull JsonNode patch) {
    var update = TaskUpdateCommand.newBuilder(TaskIdExt.of(currentTask.id()));
    jsonPatchUtil
        .applyMergePatch(TaskDto.class, currentTask, patch)
        .forEachChangedField(
            (fieldName, patchedTask) -> {
              switch (fieldName) {
                case TaskDto.TITLE_KEY -> update.title(TaskTitle.of(patchedTask.title()));
                case TaskDto.STATEMENT_KEY ->
                    update.statement(TaskStatement.of(patchedTask.statement()));
                case TaskDto.STATUS_KEY -> {
                  if (patchedTask.status() != TaskStatusDto.DRAFTED
                      && patchedTask.status() != TaskStatusDto.UNASSIGNED) {
                    throw RestException.ofFieldCannotBeSetToValue(fieldName, patchedTask.status());
                  }
                  update.drafted(patchedTask.status() == TaskStatusDto.DRAFTED);
                }
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  TaskLabelAssignmentCommand toLabelAssignmentCommand(
      @Nonnull String taskIdString, @Nonnull String labelIdString) {
    final TaskIdExt taskId =
        idMapper.toDomainThrowingOnInvalid(taskIdString, TaskIdExt::of, TaskException::ofNotFound);
    final LabelIdExt labelId =
        idMapper.toDomainThrowingOnInvalid(
            labelIdString, LabelIdExt::of, LabelException::ofNotFound);
    return new TaskLabelAssignmentCommand(taskId, labelId);
  }

  @Nonnull
  TaskFetchQuery toFetchQuery(@Nonnull String taskId) {
    return doToFetchQuery(TaskFetchRequest.ofDefault(taskId), null);
  }

  @Nonnull
  TaskFetchQuery toFetchQuery(
      @Nonnull TaskFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  TaskFetchOptions toFetchOptions(
      @Nonnull TaskFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  TaskListQuery toListQuery(@Nonnull TaskListRequest request) {
    final var query =
        TaskListQuery.newBuilder(
                paginationRequestMapper.toDomain(request.paginationOptions(), TaskCursor.class))
            .labelsLimit(request.listOptions().labelsLimit())
            .labelsSortRules(
                labelRequestMapper.mapSortRules(request.listOptions().labelsSortRules()))
            .statementSummaryCutoff(request.listOptions().statementSummaryCutoff())
            .statementHeadlineOptions(
                HeadlineOptions.newBuilder()
                    .minWords(request.listOptions().statementHeadlineMinWords())
                    .maxWords(request.listOptions().statementHeadlineMaxWords())
                    .maxFragments(request.listOptions().statementHeadlineMaxFragments())
                    .build());

    // map search query
    if (request.textSearchQuery() != null) {
      query
          .textSearchQuery(request.textSearchQuery())
          .andFilterBy(taskMatchesTextSearchQuery(request.textSearchQuery()))
          .sortBy(new TextSearchRelevanceSortRule(request.textSearchQuery(), SortDirection.DESC));
    }

    // map filters
    final Builder<Task> filters = Specification.newBuilder();

    if (request.pendingRequest() != null) {
      filters.and(taskRequestedStatusIs(request.pendingRequest()));
    }
    if (!request.spaceIds().isEmpty()) {
      final Set<SpaceIdExt> spaceIds =
          idMapper.toDomainSkippingInvalid(request.spaceIds(), SpaceIdExt::of);
      filters.and(spaceOfTaskHasIdIn(spaceIds));
    }
    if (request.creatorUserId() != null) {
      final UserIdExt creatorUserId =
          idMapper.toDomainOrNull(request.creatorUserId(), UserIdExt::of);
      if (creatorUserId != null) {
        filters.and(userIsCreatorOfTheTask(creatorUserId));
      }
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
      final Set<LabelIdExt> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelIdExt::of);
      filters.and(taskHasLabelInHierarchyOfLabelWithIdIn(labelIds));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(sortRuleMapper.toDomain(request.sortRules(), this::mapSortRule));
    }

    // map optional fields
    query.fieldsToInclude(
        request.listOptions().fieldsToInclude().stream()
            .map(this::mapListOptionalField)
            .collect(Collectors.toSet()));

    return query.build();
  }

  private @Nonnull TaskFetchQuery doToFetchQuery(
      @Nonnull TaskFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final TaskIdExt taskId =
        idMapper.toDomainThrowingOnInvalid(
            request.taskId(), TaskIdExt::of, TaskException::ofNotFound);
    return new TaskFetchQuery(taskId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull TaskFetchOptions doToFetchOptions(
      @Nonnull TaskFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return TaskFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .labelsSortRules(labelRequestMapper.mapSortRules(fetchOptionsDto.labelsSortRules()))
        .labelsLimit(fetchOptionsDto.labelsLimit())
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull TaskSortRule mapSortRule(
      @Nonnull TaskSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final TaskSortField taskSortField =
        switch (sortFieldDto) {
          case MODIFIED_AT -> TaskSortField.MODIFIED_AT;
          case TITLE -> TaskSortField.TITLE;
          case PENDING_REQUESTS -> TaskSortField.PENDING_REQUESTS;
        };
    return new TaskSortRule(taskSortField, sortDirection);
  }

  private @Nonnull TaskFetchOptionalField mapFetchOptionalField(
      @Nonnull TaskFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CREATOR -> TaskFetchOptionalField.CREATOR;
      case ASSIGNMENT -> TaskFetchOptionalField.ASSIGNMENT;
      case SPACE_ID -> TaskFetchOptionalField.SPACE_ID;
      case SPACE_NAME -> TaskFetchOptionalField.SPACE_NAME;
      case LABELS -> TaskFetchOptionalField.LABELS;
      case CAPABILITIES -> TaskFetchOptionalField.CAPABILITIES;
    };
  }

  private @Nonnull TaskListOptionalField mapListOptionalField(
      @Nonnull TaskListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CREATOR -> TaskListOptionalField.CREATOR;
      case ASSIGNMENT -> TaskListOptionalField.ASSIGNMENT;
      case SPACE_ID -> TaskListOptionalField.SPACE_ID;
      case SPACE_NAME -> TaskListOptionalField.SPACE_NAME;
      case LABELS -> TaskListOptionalField.LABELS;
    };
  }
}
