/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.strategy;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;

sealed interface RequestHandlingStrategy<
        C extends CreateRequestCmd, U extends ReviewRequestCmd, R extends Request>
    permits AssignmentProgressReviewRequestStrat,
        TeamJoinRequestStrat,
        TaskAssignmentRequestStrat,
        TeamVerificationRequestStrat {

  @Nonnull
  RequestDto createRequest(@Nonnull C createCmd);

  @Nonnull
  RequestDto getRequest(
      @Nonnull R request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nullable User reviewerUser);

  @Nonnull
  RequestDto reviewRequest(
      @Nonnull R request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nonnull SpaceMember reviewer,
      @Nonnull User reviewerUser,
      @Nonnull U reviewCmd);
}
