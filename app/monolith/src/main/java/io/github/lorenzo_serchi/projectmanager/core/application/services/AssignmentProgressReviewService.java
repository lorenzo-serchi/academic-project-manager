/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.command.AssignmentProgressReviewCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.query.AssignmentProgressReviewFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.out.AssignmentProgressReviewDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;

public interface AssignmentProgressReviewService
    extends ApplicationService<AssignmentProgressReview> {

  @Nonnull
  AssignmentProgressReviewDto createAssignmentProgressReview(
      @Nonnull AssignmentProgressReviewCreationCommand creationCmd);

  @NotNull
  AssignmentProgressReviewDto getProgressReview(@Nonnull AssignmentProgressReviewFetchQuery query);
}
