/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentActiveStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentHasHonorsStatus;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsLastActiveAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIsLastActiveBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentPublishedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentScoreIsGreaterThanOrEqualTo;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentScoreIsLessThan;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentTaskHasLabels;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.spaceOfAssignmentHasIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.usersAreAdvising;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions.RestException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentSortRuleDto.AssignmentSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.LabelRequestMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.SpaceMemberRequestMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AdvisorAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AssignmentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentSortRule.AssignmentSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentScoreDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.AssignmentStatusMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class AssignmentRequestMapper {

  private final AssignmentStatusMapper assignmentStatusMapper;
  private final IdMapper idMapper;
  private final LabelRequestMapper labelRequestMapper;
  private final SpaceMemberRequestMapper spaceMemberRequestMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final JsonPatchUtil jsonPatchUtil;

  @Inject
  AssignmentRequestMapper(
      @Nonnull AssignmentStatusMapper assignmentStatusMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull LabelRequestMapper labelRequestMapper,
      @Nonnull SpaceMemberRequestMapper spaceMemberRequestMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull JsonPatchUtil jsonPatchUtil) {
    this.assignmentStatusMapper = assignmentStatusMapper;
    this.idMapper = idMapper;
    this.labelRequestMapper = labelRequestMapper;
    this.spaceMemberRequestMapper = spaceMemberRequestMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.jsonPatchUtil = jsonPatchUtil;
  }

  @Nonnull
  AssignmentUpdateCommand toUpdateCommand(
      @Nonnull AssignmentDto currentAssignment, @Nonnull JsonNode patch) {
    var update = AssignmentUpdateCommand.newBuilder(AssignmentIdExt.of(currentAssignment.id()));
    jsonPatchUtil
        .applyMergePatch(AssignmentDto.class, currentAssignment, patch)
        .forEachChangedField(
            (fieldName, patchedAssignment) -> {
              switch (fieldName) {
                case AssignmentDto.PROGRESS_KEY ->
                    update.progress(AssignmentProgress.of(patchedAssignment.progress()));
                case AssignmentDto.SCORE_KEY -> {
                  if (patch.get(fieldName).isNull()) {
                    throw RestException.ofFieldCannotBeSetToNull(fieldName);
                  }
                  final AssignmentScoreDto patchedScore =
                      Objects.requireNonNull(patchedAssignment.score());
                  update.score(
                      AssignmentScore.of(patchedScore.value())
                          .withHonors(patchedScore.honors())
                          .build());
                }
                case AssignmentDto.STATUS_KEY ->
                    update.status(assignmentStatusMapper.toDomain(patchedAssignment.status()));
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  AdvisorAssignmentCommand toAdvisorAssignmentCommand(
      @Nonnull String assignmentIdString, @Nonnull String advisorIdString) {
    final AssignmentIdExt assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            assignmentIdString, AssignmentIdExt::of, AssignmentException::ofNotFound);
    final SpaceMemberIdExt advisorId =
        idMapper.toDomainThrowingOnInvalid(
            advisorIdString, SpaceMemberIdExt::of, SpaceMemberException::ofNotFound);
    return new AdvisorAssignmentCommand(assignmentId, advisorId);
  }

  @Nonnull
  AssignmentFetchQuery toFetchQuery(@Nonnull String assignmentId) {
    return doToFetchQuery(AssignmentFetchRequest.ofDefault(assignmentId), null);
  }

  @Nonnull
  AssignmentFetchQuery toFetchQuery(
      @Nonnull AssignmentFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  AssignmentFetchOptions toFetchOptions(
      @Nonnull AssignmentFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  AssignmentListQuery toListQuery(@Nonnull AssignmentListRequest request) {
    final var query =
        AssignmentListQuery.newBuilder(
                paginationRequestMapper.toDomain(
                    request.paginationOptions(), AssignmentCursor.class))
            .labelsLimit(request.listOptions().labelsLimit())
            .labelsSortRules(
                labelRequestMapper.mapSortRules(request.listOptions().labelsSortRules()))
            .advisorsLimit(request.listOptions().advisorsLimit())
            .advisorsSortRules(
                spaceMemberRequestMapper.mapSortRules(request.listOptions().advisorsSortRules()))
            .advisorsFieldsToInclude(Set.of(SpaceMemberListOptionalField.USER));

    // map filters
    final Builder<Assignment> filters = Specification.newBuilder();

    if (!request.spaceIds().isEmpty()) {
      final Set<SpaceIdExt> spaceIds =
          idMapper.toDomainSkippingInvalid(request.spaceIds(), SpaceIdExt::of);
      filters.and(spaceOfAssignmentHasIdIn(spaceIds));
    }
    if (!request.advisorUserIds().isEmpty()) {
      final Set<UserIdExt> advisorUserIds =
          idMapper.toDomainSkippingInvalid(request.advisorUserIds(), UserIdExt::of);
      filters.and(usersAreAdvising(advisorUserIds));
    }
    if (request.active() != null) {
      filters.and(assignmentActiveStatusIs(request.active()));
    }
    if (request.published() != null) {
      filters.and(assignmentPublishedStatusIs(request.published()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(assignmentIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(assignmentIsCreatedBefore(request.createdBefore()));
    }
    if (request.lastActiveAfterOrAt() != null) {
      filters.and(assignmentIsLastActiveAfterOrAt(request.lastActiveAfterOrAt()));
    }
    if (request.lastActiveBefore() != null) {
      filters.and(assignmentIsLastActiveBefore(request.lastActiveBefore()));
    }
    if (request.scoreGreaterThanOrEqual() != null) {
      filters.and(assignmentScoreIsGreaterThanOrEqualTo(request.scoreGreaterThanOrEqual()));
    }
    if (request.scoreLessThan() != null) {
      filters.and(assignmentScoreIsLessThan(request.scoreLessThan()));
    }
    if (request.honors() != null) {
      filters.and(assignmentHasHonorsStatus(request.honors()));
    }
    if (!request.labelIds().isEmpty()) {
      final Set<LabelIdExt> labelIds =
          idMapper.toDomainSkippingInvalid(request.labelIds(), LabelIdExt::of);
      filters.and(assignmentTaskHasLabels(labelIds));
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

  private @Nonnull AssignmentFetchQuery doToFetchQuery(
      @Nonnull AssignmentFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final AssignmentIdExt assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            request.assignmentId(), AssignmentIdExt::of, AssignmentException::ofNotFound);
    return new AssignmentFetchQuery(
        assignmentId, toFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull AssignmentFetchOptions doToFetchOptions(
      @Nonnull AssignmentFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return AssignmentFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .advisorsSortRules(
            spaceMemberRequestMapper.mapSortRules(fetchOptionsDto.advisorsSortRules()))
        .advisorsLimit(fetchOptionsDto.advisorsLimit())
        .labelsSortRules(labelRequestMapper.mapSortRules(fetchOptionsDto.labelsSortRules()))
        .labelsLimit(fetchOptionsDto.labelsLimit())
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull AssignmentSortRule mapSortRule(
      @Nonnull AssignmentSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final AssignmentSortField assignmentSortField =
        switch (sortFieldDto) {
          case PROGRESS -> AssignmentSortField.PROGRESS;
          case ASSIGNED_AT -> AssignmentSortField.ASSIGNED_AT;
          case LAST_ACTIVE_AT -> AssignmentSortField.LAST_ACTIVE_AT;
          case SCORE -> AssignmentSortField.SCORE;
        };
    return new AssignmentSortRule(assignmentSortField, sortDirection);
  }

  private @Nonnull AssignmentFetchOptionalField mapFetchOptionalField(
      @Nonnull AssignmentFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case SPACE_ID -> AssignmentFetchOptionalField.SPACE_ID;
      case SPACE_NAME -> AssignmentFetchOptionalField.SPACE_NAME;
      case TEAM -> AssignmentFetchOptionalField.TEAM;
      case ADVISORS -> AssignmentFetchOptionalField.ADVISORS;
      case TASK -> AssignmentFetchOptionalField.TASK;
      case LABELS -> AssignmentFetchOptionalField.LABELS;
      case CAPABILITIES -> AssignmentFetchOptionalField.CAPABILITIES;
    };
  }

  private @Nonnull AssignmentListOptionalField mapListOptionalField(
      @Nonnull AssignmentListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case SPACE_ID -> AssignmentListOptionalField.SPACE_ID;
      case SPACE_NAME -> AssignmentListOptionalField.SPACE_NAME;
      case TASK -> AssignmentListOptionalField.TASK;
      case TEAM -> AssignmentListOptionalField.TEAM;
      case ADVISORS -> AssignmentListOptionalField.ADVISORS;
      case LABELS -> AssignmentListOptionalField.LABELS;
    };
  }
}
