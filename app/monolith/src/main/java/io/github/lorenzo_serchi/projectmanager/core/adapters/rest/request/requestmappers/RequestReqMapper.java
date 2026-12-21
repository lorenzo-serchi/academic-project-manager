/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.requestmappers;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.requestIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.requestIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.requestReviewedStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.requesterFullNameContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.requesterHasUserId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.reviewerHasUserId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.spaceOfRequestHasIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.statusOfRequestIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.targetTaskHasId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.targetTeamHasId;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestSpecification.typeOfTheRequestIsIn;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.AssignmentProgressReviewRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.RequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.TaskAssignmentRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.TeamJoinRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.TeamVerificationRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.RequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.ReviewAssignmentProgressRequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.TaskAssignmentRequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.TeamJoinRequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.TeamVerificationRequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query.RequestFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query.RequestFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query.RequestFetchReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query.RequestListReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query.RequestSortRuleDto.RequestSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestSortRule.RequestSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.request.RequestStatusMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.request.RequestTypeMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class RequestReqMapper {

  private final RequestStatusMapper requestStatusMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper paginationRequestMapper;
  private final IdMapper idMapper;
  private final RequestTypeMapper requestTypeMapper;

  @Inject
  RequestReqMapper(
      @Nonnull RequestStatusMapper requestStatusMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull RequestTypeMapper requestTypeMapper) {
    this.requestStatusMapper = requestStatusMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.requestTypeMapper = requestTypeMapper;
  }

  public @Nonnull RequestCreationCmd toCreationCommand(
      @Nonnull RequestCreationReq req, @Nonnull UserIdExt userId) {
    return switch (req) {
      case AssignmentProgressReviewRequestCreationReq createAssignmentProgressReviewRequestReq ->
          CDI.current()
              .select(AssignmentProgressReviewRequestReqMapper.class)
              .get()
              .toCommand(createAssignmentProgressReviewRequestReq, userId);
      case TaskAssignmentRequestCreationReq createTaskAssignmentRequestReq ->
          CDI.current()
              .select(TaskAssignmentRequestReqMapper.class)
              .get()
              .toCommand(createTaskAssignmentRequestReq, userId);
      case TeamJoinRequestCreationReq createTeamJoinRequestReq ->
          CDI.current()
              .select(TeamJoinRequestReqMapper.class)
              .get()
              .toCommand(createTeamJoinRequestReq, userId);
      case TeamVerificationRequestCreationReq createTeamVerificationRequestReq ->
          CDI.current()
              .select(TeamVerificationRequestReqMapper.class)
              .get()
              .toCommand(createTeamVerificationRequestReq, userId);
    };
  }

  public @Nonnull RequestReviewCmd toReviewCommand(
      @Nonnull RequestReviewReq req, @Nonnull String requestId, @Nonnull UserIdExt userId) {
    return switch (req) {
      case ReviewAssignmentProgressRequestReviewReq reviewAssignmentProgressReviewRequestReq ->
          CDI.current()
              .select(AssignmentProgressReviewRequestReqMapper.class)
              .get()
              .toCommand(reviewAssignmentProgressReviewRequestReq, requestId, userId);
      case TaskAssignmentRequestReviewReq reviewTaskAssignmentRequestReq ->
          CDI.current()
              .select(TaskAssignmentRequestReqMapper.class)
              .get()
              .toCommand(reviewTaskAssignmentRequestReq, requestId, userId);
      case TeamJoinRequestReviewReq reviewTeamJoinRequestReq ->
          CDI.current()
              .select(TeamJoinRequestReqMapper.class)
              .get()
              .toCommand(reviewTeamJoinRequestReq, requestId, userId);
      case TeamVerificationRequestReviewReq reviewTeamVerificationRequestReq ->
          CDI.current()
              .select(TeamVerificationRequestReqMapper.class)
              .get()
              .toCommand(reviewTeamVerificationRequestReq, requestId, userId);
    };
  }

  public @Nonnull RequestFetchQuery toFetchQuery(@Nonnull String requestId) {
    return doToFetchQuery(RequestFetchReq.ofDefault(requestId), null);
  }

  public @Nonnull RequestFetchQuery toFetchQuery(
      @Nonnull RequestFetchReq req, @Nullable UserIdExt requesterUerId) {
    return doToFetchQuery(req, requesterUerId);
  }

  public @Nonnull RequestFetchOptions toFetchOptions(
      @Nonnull RequestFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  public @Nullable RequestListQuery toListQuery(
      @Nonnull RequestListReq req, @Nullable UserIdExt userId) {
    final var query =
        RequestListQuery.newBuilder(
            paginationRequestMapper.toDomain(req.paginationOptions(), RequestCursor.class));

    // map filters
    final Builder<Request> filters = Specification.newBuilder();

    if (req.requesterFullNameContains() != null) {
      filters.and(requesterFullNameContains(req.requesterFullNameContains()));
    }
    if (!req.spaceIds().isEmpty()) {
      final Set<SpaceIdExt> spaceIds =
          idMapper.toDomainSkippingInvalid(req.spaceIds(), SpaceIdExt::of);
      filters.and(spaceOfRequestHasIdIn(spaceIds));
    }
    if (req.targetTeamId() != null) {
      final TeamIdExt teamId = idMapper.toDomainOrNull(req.targetTeamId(), TeamIdExt::of);
      if (teamId != null) {
        filters.and(targetTeamHasId(teamId));
      }
    }
    if (req.targetTaskId() != null) {
      final TaskIdExt taskId = idMapper.toDomainOrNull(req.targetTaskId(), TaskIdExt::of);
      if (taskId != null) {
        filters.and(targetTaskHasId(taskId));
      }
    }
    if (req.reviewer() != null) {
      if (userId != null) {
        filters.and(reviewerHasUserId(userId));
      } else {
        return null;
      }
    }
    if (req.requester() != null) {
      if (userId != null) {
        filters.and(requesterHasUserId(userId));
      } else {
        return null;
      }
    }
    if (req.createdBefore() != null) {
      filters.and(requestIsCreatedBefore(req.createdBefore()));
    }
    if (req.createdAfterOrAt() != null) {
      filters.and(requestIsCreatedAfterOrAt(req.createdAfterOrAt()));
    }
    if (!req.types().isEmpty()) {
      final Set<RequestType> types =
          req.types().stream().map(requestTypeMapper::toDomain).collect(Collectors.toSet());
      filters.and(typeOfTheRequestIsIn(types));
    }
    if (req.status() != null) {
      final RequestStatus status = requestStatusMapper.toDomain(req.status());
      filters.and(statusOfRequestIs(status));
    }
    if (req.reviewed() != null) {
      filters.and(requestReviewedStatusIs(req.reviewed()));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!req.sortRules().isEmpty()) {
      query.sortBy(sortRuleMapper.toDomain(req.sortRules(), this::mapSortRule));
    }

    return query.build();
  }

  private @Nonnull RequestFetchQuery doToFetchQuery(
      @Nonnull RequestFetchReq request, @Nullable UserIdExt requesterUserId) {
    final RequestIdExt requestId =
        idMapper.toDomainThrowingOnInvalid(
            request.requestId(), RequestIdExt::of, RequestException::ofNotFound);
    return new RequestFetchQuery(
        requestId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull RequestFetchOptions doToFetchOptions(
      @Nonnull RequestFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return RequestFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull RequestSortRule mapSortRule(
      @Nonnull RequestSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final RequestSortField requestSortField =
        switch (sortFieldDto) {
          case CREATED_AT -> RequestSortField.CREATED_AT;
        };
    return new RequestSortRule(requestSortField, sortDirection);
  }

  private final @Nonnull RequestFetchOptionalField mapFetchOptionalField(
      @Nonnull RequestFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case CAPABILITIES -> RequestFetchOptionalField.CAPABILITIES;
    };
  }
}
