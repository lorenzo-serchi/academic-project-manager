/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.requestmappers;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateAssignmentProgressReviewRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewAssignmentProgressReviewRequestReq;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateAssignmentProgressReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewAssignmentProgressReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.exceptions.AssignmentNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.progressreview.ProgressReviewMessage;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
public non-sealed class AssignmentProgressReviewRequestReqMapper
    extends AbstractRequestReqMapper<
            CreateAssignmentProgressReviewRequestReq, ReviewAssignmentProgressReviewRequestReq> {

  @Inject
  AssignmentProgressReviewRequestReqMapper(@Nonnull IdMapper idMapper) {
    super(idMapper);
  }

  @Override
  public @Nonnull CreateRequestCmd toCommand(
      @Nonnull CreateAssignmentProgressReviewRequestReq req, @Nonnull UserId userId) {
    final AssignmentId assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            req.assignmentId(), AssignmentId::of, AssignmentNotFoundException::new);
    final var createRequestCmd =
        CreateAssignmentProgressReviewRequestCmd.newBuilder().assignmentId(assignmentId);
    return super.toCommand(createRequestCmd, req, userId).build();
  }

  @Override
  public @Nonnull ReviewRequestCmd toCommand(
      @Nonnull ReviewAssignmentProgressReviewRequestReq req,
      @Nonnull String requestId,
      @Nonnull UserId userId) {
    final var reviewRequestCmd =
        ReviewAssignmentProgressReviewRequestCmd.newBuilder()
            .progressReviewMessage(ProgressReviewMessage.of(req.progressReviewMessage()))
            .updatedProgress(AssignmentProgress.of(req.updatedProgress()));
    return super.toCommand(reviewRequestCmd, req, requestId, userId).build();
  }
}
