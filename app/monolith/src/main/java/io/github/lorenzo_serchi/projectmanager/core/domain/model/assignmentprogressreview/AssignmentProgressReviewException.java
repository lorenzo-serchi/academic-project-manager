/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class AssignmentProgressReviewException extends DomainException {

  private AssignmentProgressReviewException(
      @Nonnull AssignmentProgressReviewError assignmentProgressReviewError, Serializable... args) {
    super(assignmentProgressReviewError, args);
  }

  public static @Nonnull AssignmentProgressReviewException ofNotFound(
      @Nonnull AssignmentProgressReviewIdExt assignmentProgressReviewId) {
    return new AssignmentProgressReviewException(
        AssignmentProgressReviewError.NOT_FOUND, assignmentProgressReviewId.toString());
  }

  public static @Nonnull AssignmentProgressReviewException ofNotFound(
      @Nonnull String assignmentProgressReviewIdString) {
    return new AssignmentProgressReviewException(
        AssignmentProgressReviewError.NOT_FOUND, assignmentProgressReviewIdString);
  }

  public static @Nonnull AssignmentProgressReviewException ofNotCreatableForArchivedAssignment() {
    return new AssignmentProgressReviewException(
        AssignmentProgressReviewError.NOT_CREATABLE_FOR_ARCHIVED_ASSIGNMENT);
  }

  public enum AssignmentProgressReviewError implements DomainError {
    NOT_FOUND("assignment_progress_review.not_found"),

    /** Cannot create an assignment progress review for an archived assignment. */
    NOT_CREATABLE_FOR_ARCHIVED_ASSIGNMENT(
        "assignment_progress_review.not_creatable_in_archived_assignment");

    private final String errorId;

    AssignmentProgressReviewError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
