/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignmentprogressreview.out.AssignmentProgressReviewDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;

@ApplicationScoped
public class AssignmentProgressReviewMapper {

  public @Nonnull AssignmentProgressReviewDto toAppDto(
      @Nonnull AssignmentProgressReview progressReview) {
    return AssignmentProgressReviewDto.newBuilder()
        .id(progressReview.getReviewId().toString())
        .message(progressReview.getMessage().getText())
        .updatedProgress(progressReview.getUpdatedProgress().getPercentage())
        .createdAt(progressReview.getCreatedAt())
        .build();
  }
}
