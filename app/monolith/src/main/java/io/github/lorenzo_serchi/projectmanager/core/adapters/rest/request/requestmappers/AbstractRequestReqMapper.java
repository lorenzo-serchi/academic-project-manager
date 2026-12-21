/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.requestmappers;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.RequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.RequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public abstract sealed class AbstractRequestReqMapper<
        C extends RequestCreationReq, R extends RequestReviewReq>
    permits AssignmentProgressReviewRequestReqMapper,
        TaskAssignmentRequestReqMapper,
        TeamJoinRequestReqMapper,
        TeamVerificationRequestReqMapper {

  protected final IdMapper idMapper;

  protected AbstractRequestReqMapper(@Nonnull IdMapper idMapper) {
    this.idMapper = idMapper;
  }

  public abstract @Nonnull RequestCreationCmd toCommand(@Nonnull C req, @Nonnull UserIdExt userId);

  public abstract @Nonnull RequestReviewCmd toCommand(
      @Nonnull R req, @Nonnull String requestId, @Nonnull UserIdExt userId);

  protected final <B extends Builder<B>> Builder<B> toCommand(
      @Nonnull Builder<B> createCmd, @Nonnull C req, @Nonnull UserIdExt userId) {
    return createCmd.message(RequestMessage.of(req.message())).requesterUserId(userId);
  }

  protected final <B extends RequestReviewCmd.Builder<B>> RequestReviewCmd.Builder<B> toCommand(
      @Nonnull RequestReviewCmd.Builder<B> review,
      @Nonnull R req,
      @Nonnull String requestIdString,
      @Nonnull UserIdExt reviewerUserId) {
    final boolean accepted =
        switch (req.decisionType()) {
          case ACCEPT -> true;
          case DENY -> false;
        };

    final RequestIdExt requestId =
        idMapper.toDomainThrowingOnInvalid(
            requestIdString, RequestIdExt::of, RequestException::ofNotFound);

    if (req.reasonOfDenial() != null) {
      review.reasonOfDenial(RequestMessage.of(req.reasonOfDenial()));
    }

    return review.requestId(requestId).accepted(accepted).reviewerUserId(reviewerUserId);
  }
}
