/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.request.projectors;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.time.Instant;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.sorting.JpaSortRules;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestSortRule.RequestSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.RequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

public abstract sealed class AbstractRequestProjector
    permits AssignmentProgressReviewRequestProjector,
        TaskAssignmentRequestProjector,
        TeamJoinRequestProjector,
        TeamVerificationRequestProjector {

  // non-optional fields
  private static final String DB_ID_ALIAS = "request_id";
  private static final String REQUEST_ID_ALIAS = "request_requestId";
  private static final String SPACE_ID_ALIAS = "request_spaceId";
  private static final String SPACE_NAME_ALIAS = "request_spaceName";
  private static final String STATUS_ALIAS = "request_status";
  private static final String MESSAGE_ALIAS = "request_message";
  private static final String REASON_OF_DENIAL_ALIAS = "request_reasonOfDenial";
  private static final String REQUESTER_ALIAS = "request_requester";
  private static final String REVIEWER_ALIAS = "request_reviewer";
  private static final String CREATED_AT_ALIAS = "request_createdAt";
  private static final String REVIEWED_AT_ALIAS = "request_reviewedAt";

  @SuppressWarnings("unchecked")
  static @Nonnull <B extends JpaBasicProjection.Builder<B>> B projectBaseFields(
      @Nonnull From<?, Request> request,
      @Nonnull JpaUserProjectionBundle userProjector,
      @Nonnull JpaContext ctx) {
    // FIXME [performance] 5 joins (!) - add the requester and reviewer info in subsequent queries
    final Join<Request, Space> requestSpace = ctx.join(request, Request_.space);
    final Join<Request, SpaceMember> requester = ctx.join(request, Request_.requester);
    final Join<SpaceMember, User> requesterUser = ctx.join(requester, SpaceMember_.user);
    final Join<Request, SpaceMember> reviewer = ctx.join(request, Request_.reviewer, JoinType.LEFT);
    final Join<SpaceMember, User> reviewerUser =
        ctx.join(reviewer, SpaceMember_.user, JoinType.LEFT);

    return (B)
        JpaBasicProjection.newBuilder()
            .addSelections(
                request.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                request.get(Request_.requestId).alias(REQUEST_ID_ALIAS),
                requestSpace.get(Space_.spaceId).alias(SPACE_ID_ALIAS),
                requestSpace.get(Space_.name).alias(SPACE_NAME_ALIAS),
                request.get(Request_.status).alias(STATUS_ALIAS),
                request.get(Request_.message).alias(MESSAGE_ALIAS),
                request.get(Request_.reasonOfDenial).alias(REASON_OF_DENIAL_ALIAS),
                request.get(Request_.createdAt).alias(CREATED_AT_ALIAS),
                request.get(Request_.reviewedAt).alias(REVIEWED_AT_ALIAS))
            .addProjection(
                userProjector.projectNonOptionalFields(requesterUser, ctx),
                userProjector.getProjectionType(),
                REQUESTER_ALIAS)
            .addProjection(
                userProjector.projectNonOptionalFields(reviewerUser, ctx),
                userProjector.getProjectionType(),
                REVIEWER_ALIAS);
  }

  static @Nonnull RequestCursor extractCursor(
      @Nonnull JpaAbstractBaseProjection proj,
      @Nonnull JpaSortRules sortRules,
      @Nonnull Tuple t,
      @Nonnull Instant now) {
    return RequestCursor.of(
        FieldCursor.ofNullable(proj.get(DB_ID_ALIAS, Long.class, t), sortRules.getDirectionForId()),
        FieldCursor.ofNullable(
            proj.get(CREATED_AT_ALIAS, Instant.class, t),
            sortRules.getDirectionForFieldOrNull(RequestSortField.CREATED_AT)),
        now);
  }

  abstract @Nonnull List<Selection<?>> projectAdditionalFields(
      @Nonnull Root<Request> request, @Nullable RequestListQuery query, @Nonnull JpaContext ctx);

  abstract @Nonnull RequestEntityDto toEntityDto(
      @Nonnull JpaAbstractBaseProjection proj, @Nonnull Tuple t);

  protected <B extends RequestEntityDto.Builder<B>> RequestEntityDto.Builder<B> toEntityDto(
      @Nonnull RequestEntityDto.Builder<B> requestEntityDtoBuilder,
      @Nonnull Tuple tuple,
      @Nonnull JpaAbstractBaseProjection proj,
      @Nonnull JpaUserProjectionBundle userProjectionBundle) {
    return requestEntityDtoBuilder
        .id(proj.get(DB_ID_ALIAS, Long.class, tuple))
        .requestId(proj.get(REQUEST_ID_ALIAS, RequestIdExt.class, tuple))
        .spaceId(proj.get(SPACE_ID_ALIAS, SpaceIdExt.class, tuple))
        .spaceName(proj.get(SPACE_NAME_ALIAS, SpaceName.class, tuple))
        .status(proj.get(STATUS_ALIAS, RequestStatus.class, tuple))
        .message(proj.get(MESSAGE_ALIAS, RequestMessage.class, tuple))
        .reasonOfDenial(proj.get(REASON_OF_DENIAL_ALIAS, RequestMessage.class, tuple))
        .requester(
            userProjectionBundle
                .extractEntityDto(
                    proj.get(REQUESTER_ALIAS, userProjectionBundle.getProjectionType()), tuple)
                .toSummaryDto())
        .reviewer(
            userProjectionBundle
                .extractEntityDto(
                    proj.get(REVIEWER_ALIAS, userProjectionBundle.getProjectionType()), tuple)
                .toSummaryDto())
        .createdAt(proj.get(CREATED_AT_ALIAS, Instant.class, tuple))
        .reviewedAt(proj.get(REVIEWED_AT_ALIAS, Instant.class, tuple));
  }
}
