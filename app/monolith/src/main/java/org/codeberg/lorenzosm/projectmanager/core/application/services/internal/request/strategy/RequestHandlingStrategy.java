/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal.request.strategy;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.Request;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;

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
