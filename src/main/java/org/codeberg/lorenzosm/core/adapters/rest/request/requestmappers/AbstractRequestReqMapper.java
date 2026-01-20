/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.requestmappers;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewRequestReq;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd.Builder;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.request.exceptions.RequestNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public abstract sealed class AbstractRequestReqMapper<
        C extends CreateRequestReq, R extends ReviewRequestReq>
    permits AssignmentProgressReviewRequestReqMapper,
        TaskAssignmentRequestReqMapper,
        TeamJoinRequestReqMapper,
        TeamVerificationRequestReqMapper {

  protected final IdMapper idMapper;

  protected AbstractRequestReqMapper(@Nonnull IdMapper idMapper) {
    this.idMapper = idMapper;
  }

  public abstract @Nonnull CreateRequestCmd toCommand(@Nonnull C req, @Nonnull UserId userId);

  public abstract @Nonnull ReviewRequestCmd toCommand(
      @Nonnull R req, @Nonnull String requestId, @Nonnull UserId userId);

  protected final <B extends Builder<B>> Builder<B> toCommand(
      @Nonnull Builder<B> createCmd, @Nonnull C req, @Nonnull UserId userId) {
    return createCmd.message(RequestMessage.of(req.message())).requesterUserId(userId);
  }

  protected final <B extends ReviewRequestCmd.Builder<B>> ReviewRequestCmd.Builder<B> toCommand(
      @Nonnull ReviewRequestCmd.Builder<B> review,
      @Nonnull R req,
      @Nonnull String requestIdString,
      @Nonnull UserId reviewerUserId) {
    final boolean accepted =
        switch (req.decisionType()) {
          case ACCEPT -> true;
          case DENY -> false;
        };

    final RequestId requestId =
        idMapper.toDomainThrowingOnInvalid(
            requestIdString, RequestId::of, RequestNotFoundException::new);

    if (req.getReasonOfDenial() != null) {
      review.reasonOfDenial(RequestMessage.of(req.getReasonOfDenial()));
    }

    return review.requestId(requestId).accepted(accepted).reviewerUserId(reviewerUserId);
  }
}
