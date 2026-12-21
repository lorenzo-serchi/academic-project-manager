/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal.request.strategy;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

sealed interface RequestHandlingStrategy<
        C extends RequestCreationCmd, U extends RequestReviewCmd, R extends Request>
    permits AssignmentProgressReviewRequestStrat,
        TeamJoinRequestStrat,
        TaskAssignmentRequestStrat,
        TeamVerificationRequestStrat {

  @Nonnull
  Request createRequest(@Nonnull C createCmd);

  void reviewRequest(@Nonnull R request, @Nonnull SpaceMember reviewer, @Nonnull U reviewCmd);
}
