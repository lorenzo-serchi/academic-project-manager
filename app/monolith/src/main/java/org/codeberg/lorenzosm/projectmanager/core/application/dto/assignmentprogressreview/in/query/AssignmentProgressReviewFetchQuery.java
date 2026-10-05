/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.assignmentprogressreview.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReviewIdExt;

public record AssignmentProgressReviewFetchQuery(
    @Nonnull AssignmentProgressReviewIdExt progressReviewId) {

  public AssignmentProgressReviewFetchQuery {
    Objects.requireNonNull(progressReviewId);
  }
}
