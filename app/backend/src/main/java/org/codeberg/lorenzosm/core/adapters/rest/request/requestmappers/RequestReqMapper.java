/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.requestmappers;

import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.requestIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.requestIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.requestReviewedStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.requesterFullNameContains;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.requesterOfRequestHasUserId;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.reviewerOfRequestHasUserId;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.spaceOfRequestHasIdIn;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.statusOfRequestIs;
import static org.codeberg.lorenzosm.core.application.dto.request.in.RequestSpecification.typeOfRequestIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.GetRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.ListRequestsReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.RequestSortRuleDto.RequestSortFieldDto;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateAssignmentProgressReviewRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateTaskAssignmentRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateTeamJoinRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateTeamVerificationRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewAssignmentProgressReviewRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewTaskAssignmentRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewTeamJoinRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewTeamVerificationRequestReq;
import org.codeberg.lorenzosm.core.application.dto.request.in.GetRequestQuery;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSortRule;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestSortRule.RequestSortField;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.mappers.request.RequestStatusMapper;
import org.codeberg.lorenzosm.core.application.mappers.request.RequestTypeMapper;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestStatus;
import org.codeberg.lorenzosm.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.core.domain.model.request.exceptions.RequestNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class RequestReqMapper {

  private final RequestStatusMapper requestStatusMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper<Request, RequestCursor> paginationRequestMapper;
  private final IdMapper idMapper;
  private final RequestTypeMapper requestTypeMapper;

  @Inject
  RequestReqMapper(
      @Nonnull RequestStatusMapper requestStatusMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper<Request, RequestCursor> paginationRequestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull RequestTypeMapper requestTypeMapper) {
    this.requestStatusMapper = requestStatusMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
    this.idMapper = idMapper;
    this.requestTypeMapper = requestTypeMapper;
  }

  public @Nonnull GetRequestQuery toQuery(@Nonnull GetRequestReq req) {
    final RequestId requestId =
        idMapper.toDomainThrowingOnInvalid(
            req.requestId(), RequestId::of, RequestNotFoundException::new);
    return new GetRequestQuery(requestId);
  }

  public @Nullable Query<Request, RequestCursor> toQuery(
      @Nonnull ListRequestsReq req, @Nullable UserId userId) {
    final var query =
        Query.newBuilder(
            paginationRequestMapper.toQuery(req.paginationRequest(), RequestCursor.class));

    // map filters
    final SpecificationBuilder<Request> filters = SpecificationBuilder.newBuilder();

    if (req.requesterFullNameContains() != null) {
      filters.and(requesterFullNameContains(req.requesterFullNameContains()));
    }
    if (!req.spaceIds().isEmpty()) {
      final Set<SpaceId> spaceIds = idMapper.toDomainSkippingInvalid(req.spaceIds(), SpaceId::of);
      filters.and(spaceOfRequestHasIdIn(spaceIds));
    }
    if (req.reviewer() != null) {
      if (userId != null) {
        filters.and(reviewerOfRequestHasUserId(userId));
      } else {
        return null;
      }
    }
    if (req.requester() != null) {
      if (userId != null) {
        filters.and(requesterOfRequestHasUserId(userId));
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
    if (req.type() != null) {
      final RequestType type = requestTypeMapper.toDomain(req.type());
      filters.and(typeOfRequestIs(type));
    }
    if (req.status() != null) {
      final RequestStatus status = requestStatusMapper.toDomain(req.status());
      filters.and(statusOfRequestIs(status));
    }
    if (req.reviewed() != null) {
      filters.and(requestReviewedStatusIs(req.reviewed()));
    }

    query.filter(filters.build());

    // map sorting
    if (!req.sortRules().isEmpty()) {
      final SortRules<Request> sortRules =
          sortRuleMapper.toDomain(req.sortRules(), RequestSortFieldDto.class, this::mapSortRule);
      if (sortRules != null) {
        query.sortBy(sortRules);
      }
    }

    return query.build();
  }

  private @Nonnull FieldSortRule<Request> mapSortRule(
      @Nonnull RequestSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final RequestSortField requestSortField =
        switch (sortFieldDto) {
          case CREATED_AT -> RequestSortField.CREATED_AT;
        };
    return new RequestSortRule(requestSortField, sortDirection);
  }

  public @Nonnull CreateRequestCmd toCommand(
      @Nonnull CreateRequestReq req, @Nonnull UserId userId) {
    return switch (req) {
      case CreateAssignmentProgressReviewRequestReq createAssignmentProgressReviewRequestReq ->
          CDI.current()
              .select(AssignmentProgressReviewRequestReqMapper.class)
              .get()
              .toCommand(createAssignmentProgressReviewRequestReq, userId);
      case CreateTaskAssignmentRequestReq createTaskAssignmentRequestReq ->
          CDI.current()
              .select(TaskAssignmentRequestReqMapper.class)
              .get()
              .toCommand(createTaskAssignmentRequestReq, userId);
      case CreateTeamJoinRequestReq createTeamJoinRequestReq ->
          CDI.current()
              .select(TeamJoinRequestReqMapper.class)
              .get()
              .toCommand(createTeamJoinRequestReq, userId);
      case CreateTeamVerificationRequestReq createTeamVerificationRequestReq ->
          CDI.current()
              .select(TeamVerificationRequestReqMapper.class)
              .get()
              .toCommand(createTeamVerificationRequestReq, userId);
    };
  }

  public @Nonnull ReviewRequestCmd toCommand(
      @Nonnull ReviewRequestReq req, @Nonnull String requestId, @Nonnull UserId userId) {
    return switch (req) {
      case ReviewAssignmentProgressReviewRequestReq reviewAssignmentProgressReviewRequestReq ->
          CDI.current()
              .select(AssignmentProgressReviewRequestReqMapper.class)
              .get()
              .toCommand(reviewAssignmentProgressReviewRequestReq, requestId, userId);
      case ReviewTaskAssignmentRequestReq reviewTaskAssignmentRequestReq ->
          CDI.current()
              .select(TaskAssignmentRequestReqMapper.class)
              .get()
              .toCommand(reviewTaskAssignmentRequestReq, requestId, userId);
      case ReviewTeamJoinRequestReq reviewTeamJoinRequestReq ->
          CDI.current()
              .select(TeamJoinRequestReqMapper.class)
              .get()
              .toCommand(reviewTeamJoinRequestReq, requestId, userId);
      case ReviewTeamVerificationRequestReq reviewTeamVerificationRequestReq ->
          CDI.current()
              .select(TeamVerificationRequestReqMapper.class)
              .get()
              .toCommand(reviewTeamVerificationRequestReq, requestId, userId);
    };
  }
}
