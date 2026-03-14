/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.request.projectors;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.time.Instant;
import java.util.List;
import java.util.function.ToLongFunction;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.adapters.persistence.user.UserProjector;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.request.RequestStatus;
import org.codeberg.lorenzosm.core.domain.model.request.Request_;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;

abstract sealed class AbstractRequestProjector
    permits AssignmentProgressReviewRequestProjector,
        TaskAssignmentRequestProjector,
        TeamJoinRequestProjector,
        TeamVerificationRequestProjector {

  private static final String REQUEST_DB_ID_ALIAS = "request-id";
  private static final String REQUEST_ID_ALIAS = "request-request_id";
  private static final String SPACE_ID_ALIAS = "request-space_id";
  private static final String STATUS_ALIAS = "request-status";
  private static final String MESSAGE_ALIAS = "request-message";
  private static final String REASON_OF_DENIAL_ALIAS = "request-reason_of_denial";
  private static final String REQUESTER_ALIAS = "request-requester";
  private static final String REVIEWER_ALIAS = "request-reviewer";
  private static final String CREATED_AT_ALIAS = "request-created_at";
  private static final String REVIEWED_AT_ALIAS = "request-reviewed_at";

  static @Nonnull ToLongFunction<Tuple> getIdFunction() {
    return tuple -> tuple.get(REQUEST_DB_ID_ALIAS, Long.class);
  }

  static @Nonnull List<Selection<?>> project(
      @Nonnull Root<Request> request,
      @Nonnull UserProjector userProjector,
      @Nonnull CriteriaBuilder cb) {
    return List.of(
        request.get(AbstractBaseEntity_.id).alias(REQUEST_DB_ID_ALIAS),
        request.get(Request_.requestId).alias(REQUEST_ID_ALIAS),
        request.join(Request_.space).get(Space_.spaceId).alias(SPACE_ID_ALIAS),
        request.get(Request_.status).alias(STATUS_ALIAS),
        request.get(Request_.message).alias(MESSAGE_ALIAS),
        request.get(Request_.reasonOfDenial).alias(REASON_OF_DENIAL_ALIAS),
        userProjector
            .project(
                request
                    .join(Request_.requester, JoinType.LEFT)
                    .join(SpaceMember_.user, JoinType.LEFT),
                cb)
            .alias(REQUESTER_ALIAS),
        userProjector
            .project(
                request
                    .join(Request_.reviewer, JoinType.LEFT)
                    .join(SpaceMember_.user, JoinType.LEFT),
                cb)
            .alias(REVIEWER_ALIAS),
        request.get(Request_.createdAt).alias(CREATED_AT_ALIAS),
        request.get(Request_.reviewedAt).alias(REVIEWED_AT_ALIAS));
  }

  @Nonnull
  static RequestCursor extractCursor(@Nonnull Tuple tuple) {
    return new RequestCursor(
        getIdFunction().applyAsLong(tuple), tuple.get(CREATED_AT_ALIAS, Instant.class));
  }

  abstract @Nonnull List<Selection<?>> project(
      @Nonnull Root<Request> request, @Nonnull CriteriaBuilder cb);

  abstract @Nonnull RequestEntityDto fromTuple(@Nonnull Tuple tuple);

  <B extends RequestEntityDto.Builder<B>> RequestEntityDto.Builder<B> fromTuple(
      @Nonnull RequestEntityDto.Builder<B> requestEntityDtoBuilder, @Nonnull Tuple tuple) {
    final UserEntityDto reviewerDto = tuple.get(REVIEWER_ALIAS, UserEntityDto.class);

    return requestEntityDtoBuilder
        .id(getIdFunction().applyAsLong(tuple))
        .requestId(tuple.get(REQUEST_ID_ALIAS, RequestId.class))
        .spaceId(tuple.get(SPACE_ID_ALIAS, SpaceId.class))
        .status(tuple.get(STATUS_ALIAS, RequestStatus.class))
        .message(tuple.get(MESSAGE_ALIAS, RequestMessage.class))
        .reasonOfDenial(tuple.get(REASON_OF_DENIAL_ALIAS, RequestMessage.class))
        .requester(tuple.get(REQUESTER_ALIAS, UserEntityDto.class))
        .reviewer(reviewerDto.id() != null ? reviewerDto : null)
        .createdAt(tuple.get(CREATED_AT_ALIAS, Instant.class))
        .reviewedAt(tuple.get(REVIEWED_AT_ALIAS, Instant.class));
  }
}
