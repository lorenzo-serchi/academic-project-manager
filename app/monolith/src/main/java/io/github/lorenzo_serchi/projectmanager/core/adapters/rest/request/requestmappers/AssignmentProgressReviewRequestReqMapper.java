/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.requestmappers;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.AssignmentProgressReviewRequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.ReviewAssignmentProgressRequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.AssignmentProgressReviewRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.ReviewAssignmentProgressRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

// Quarkus specific annotation. This can simply be removed in a standard Jakarta EE environment.
// This is needed as the bean is instantiated manually.
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
public non-sealed class AssignmentProgressReviewRequestReqMapper
    extends AbstractRequestReqMapper<
        AssignmentProgressReviewRequestCreationReq, ReviewAssignmentProgressRequestReviewReq> {

  @Inject
  AssignmentProgressReviewRequestReqMapper(@Nonnull IdMapper idMapper) {
    super(idMapper);
  }

  @Override
  public @Nonnull RequestCreationCmd toCommand(
      @Nonnull AssignmentProgressReviewRequestCreationReq req, @Nonnull UserIdExt userId) {
    final AssignmentIdExt assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            req.assignmentId(), AssignmentIdExt::of, AssignmentException::ofNotFound);
    final var createRequestCmd =
        AssignmentProgressReviewRequestCreationCmd.newBuilder().assignmentId(assignmentId);
    return super.toCommand(createRequestCmd, req, userId).build();
  }

  @Override
  public @Nonnull RequestReviewCmd toCommand(
      @Nonnull ReviewAssignmentProgressRequestReviewReq req,
      @Nonnull String requestId,
      @Nonnull UserIdExt userId) {
    final var reviewRequestCmd =
        ReviewAssignmentProgressRequestReviewCmd.newBuilder()
            .progressReviewMessage(ProgressReviewMessage.of(req.progressReviewMessage()))
            .updatedProgress(AssignmentProgress.of(req.updatedProgress()));
    return super.toCommand(reviewRequestCmd, req, requestId, userId).build();
  }
}
