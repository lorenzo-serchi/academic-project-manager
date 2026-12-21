/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.events.AssignmentProgressReviewEventFactory.assignmentProgressReviewed;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AggregateRoot;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.events.AssignmentProgressReviewEvent;

@Entity
public class AssignmentProgressReview
    extends AggregateRoot<AssignmentProgressReviewIdExt, AssignmentProgressReviewEvent> {

  @Embedded private @NotNull AssignmentProgressReviewIdExt reviewId;

  @ManyToOne(optional = false)
  private @NotNull Assignment assignment;

  @Embedded private @NotNull ProgressReviewMessage message;

  @Embedded
  @AttributeOverride(
      name = AssignmentProgress_.PERCENTAGE,
      column = @Column(name = "updated_progress"))
  private @NotNull AssignmentProgress updatedProgress;

  private @NotNull @PastOrPresent Instant createdAt;

  // TODO [deletion] add tombstonedAt

  protected AssignmentProgressReview() {}

  AssignmentProgressReview(
      @Nonnull AssignmentProgressReviewIdExt reviewId,
      @Nonnull Assignment assignment,
      @Nonnull ProgressReviewMessage message,
      @Nonnull AssignmentProgress updatedProgress,
      @Nonnull Instant now) {
    this.reviewId = Objects.requireNonNull(reviewId);
    this.assignment = Objects.requireNonNull(assignment);
    this.message = Objects.requireNonNull(message);
    this.updatedProgress = Objects.requireNonNull(updatedProgress);
    this.createdAt = now;
  }

  static @Nonnull AssignmentProgressReview of(
      @Nonnull AssignmentProgressReviewIdExt reviewId,
      @Nonnull Assignment assignment,
      @Nonnull ProgressReviewMessage message,
      @Nonnull AssignmentProgress updatedProgress,
      @Nonnull Instant now) {
    final AssignmentProgressReview progressReview =
        new AssignmentProgressReview(reviewId, assignment, message, updatedProgress, now);
    progressReview.raiseEvent(assignmentProgressReviewed(progressReview, now));
    return progressReview;
  }

  public @Nonnull AssignmentProgressReviewIdExt getReviewId() {
    return reviewId;
  }

  public @Nonnull Assignment getAssignment() {
    return assignment;
  }

  public @Nonnull ProgressReviewMessage getMessage() {
    return message;
  }

  public @Nonnull AssignmentProgress getUpdatedProgress() {
    return updatedProgress;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(reviewId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentProgressReview that)) {
      return false;
    }
    return Objects.equals(reviewId, that.reviewId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", AssignmentProgressReview.class.getSimpleName() + "[", "]")
        .add("reviewId=" + reviewId)
        .toString();
  }

  public enum AssignmentProgressReviewLoadableField implements EntityLoadableField {
    ASSIGNMENT
  }
}
