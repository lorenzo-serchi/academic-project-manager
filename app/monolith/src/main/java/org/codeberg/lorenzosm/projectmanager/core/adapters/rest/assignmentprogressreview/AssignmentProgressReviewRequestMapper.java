/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.assignmentprogressreview;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.assignmentprogressreview.dto.AssignmentProgressReviewCreationRequest;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.assignmentprogressreview.dto.AssignmentProgressReviewFetchRequest;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignmentprogressreview.in.command.AssignmentProgressReviewCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignmentprogressreview.in.query.AssignmentProgressReviewFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;

@ApplicationScoped
public class AssignmentProgressReviewRequestMapper {

  private final IdMapper idMapper;

  @Inject
  AssignmentProgressReviewRequestMapper(@Nonnull IdMapper idMapper) {
    this.idMapper = idMapper;
  }

  @Nonnull
  AssignmentProgressReviewCreationCommand toCreationCommand(
      @Nonnull AssignmentProgressReviewCreationRequest request) {
    return AssignmentProgressReviewCreationCommand.newBuilder()
        .assignmentId(
            idMapper.toDomainThrowingOnInvalid(
                request.assignmentId(), AssignmentIdExt::of, AssignmentException::ofNotFound))
        .message(ProgressReviewMessage.of(request.message()))
        .updatedProgress(AssignmentProgress.of(request.updatedProgress()))
        .build();
  }

  public @Nonnull AssignmentProgressReviewFetchQuery toFetchQuery(
      @Nonnull AssignmentProgressReviewFetchRequest request) {
    return new AssignmentProgressReviewFetchQuery(
        idMapper.toDomainThrowingOnInvalid(
            request.assignmentProgressReviewId(),
            AssignmentProgressReviewIdExt::of,
            AssignmentProgressReviewException::ofNotFound));
  }
}
