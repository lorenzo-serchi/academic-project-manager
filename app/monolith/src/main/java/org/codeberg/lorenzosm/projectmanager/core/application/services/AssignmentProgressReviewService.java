/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignmentprogressreview.in.command.AssignmentProgressReviewCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignmentprogressreview.in.query.AssignmentProgressReviewFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignmentprogressreview.out.AssignmentProgressReviewDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;

public interface AssignmentProgressReviewService
    extends ApplicationService<AssignmentProgressReview> {

  @Nonnull
  AssignmentProgressReviewDto createAssignmentProgressReview(
      @Nonnull AssignmentProgressReviewCreationCommand creationCmd);

  @NotNull
  AssignmentProgressReviewDto getProgressReview(@Nonnull AssignmentProgressReviewFetchQuery query);
}
