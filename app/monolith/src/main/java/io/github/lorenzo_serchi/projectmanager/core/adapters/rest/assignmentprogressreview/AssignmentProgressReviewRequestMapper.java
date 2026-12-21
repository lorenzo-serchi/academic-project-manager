/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview.dto.AssignmentProgressReviewCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview.dto.AssignmentProgressReviewFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.command.AssignmentProgressReviewCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.query.AssignmentProgressReviewFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;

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
