/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.requestmappers;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.requestIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.requestIsCreatedBefore;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.requestReviewedStatusIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.requesterFullNameContains;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.requesterHasUserId;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.reviewerHasUserId;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.spaceOfRequestHasIdIn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.statusOfRequestIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.targetTaskHasId;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.targetTeamHasId;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestSpecification.typeOfTheRequestIsIn;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.inject.Inject;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.projectmanager.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.Builder;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.creation.AssignmentProgressReviewRequestCreationReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.creation.RequestCreationReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.creation.TaskAssignmentRequestCreationReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.creation.TeamJoinRequestCreationReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.creation.TeamVerificationRequestCreationReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.review.RequestReviewReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.review.ReviewAssignmentProgressRequestReviewReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.review.TaskAssignmentRequestReviewReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.review.TeamJoinRequestReviewReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.command.review.TeamVerificationRequestReviewReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.query.RequestFetchOptionalFieldDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.query.RequestFetchOptionsDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.query.RequestFetchReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.query.RequestListReq;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.in.query.RequestSortRuleDto.RequestSortFieldDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestFetchOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestSortRule;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestSortRule.RequestSortField;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.request.RequestStatusMapper;
import org.codeberg.lorenzosm.projectmanager.core.application.mappers.request.RequestTypeMapper;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestStatus;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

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
