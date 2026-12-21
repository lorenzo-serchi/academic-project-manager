/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;

public record AssignmentProgressReviewFetchQuery(
    @Nonnull AssignmentProgressReviewIdExt progressReviewId) {

  public AssignmentProgressReviewFetchQuery {
    Objects.requireNonNull(progressReviewId);
  }
}
