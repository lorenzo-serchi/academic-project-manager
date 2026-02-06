/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.progressreview;

import static org.codeberg.lorenzosm.core.domain.model.progressreview.events.AssignmentProgressReviewEventFactory.assignmentProgressReviewed;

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
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress_;
import org.codeberg.lorenzosm.core.domain.model.progressreview.events.AssignmentProgressReviewEvent;

@Entity
public class AssignmentProgressReview
    extends AggregateRoot<AssignmentProgressReviewId, AssignmentProgressReviewEvent> {

  @Embedded
  private @NotNull AssignmentProgressReviewId reviewId;

  @ManyToOne(optional = false)
  private @NotNull Assignment assignment;

  @Embedded
  private @NotNull ProgressReviewMessage message;

  @Embedded
  @AttributeOverride(
      name = AssignmentProgress_.PERCENTAGE,
      column = @Column(name = "updated_progress"))
  private @NotNull AssignmentProgress updatedProgress;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  protected AssignmentProgressReview() {}

  AssignmentProgressReview(
      @Nonnull AssignmentProgressReviewId reviewId,
      @Nonnull Assignment assignment,
      @Nonnull ProgressReviewMessage message,
      @Nonnull AssignmentProgress updatedProgress) {
    this.reviewId = Objects.requireNonNull(reviewId);
    this.assignment = Objects.requireNonNull(assignment);
    this.message = Objects.requireNonNull(message);
    this.updatedProgress = Objects.requireNonNull(updatedProgress);
    this.createdAt = Instant.now();
  }

  static @Nonnull AssignmentProgressReview of(
      @Nonnull AssignmentProgressReviewId reviewId,
      @Nonnull Assignment assignment,
      @Nonnull ProgressReviewMessage message,
      @Nonnull AssignmentProgress updatedProgress) {
    final AssignmentProgressReview progressReview =
        new AssignmentProgressReview(reviewId, assignment, message, updatedProgress);
    progressReview.raiseEvent(
        assignmentProgressReviewed(reviewId, assignment.getAssignmentId(), updatedProgress));
    return progressReview;
  }

  public @Nonnull AssignmentProgressReviewId getReviewId() {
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
  public boolean equals(Object o) {
    if (!(o instanceof AssignmentProgressReview that)) {
      return false;
    }
    return Objects.equals(reviewId, that.reviewId);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(reviewId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", AssignmentProgressReview.class.getSimpleName() + "[", "]")
        .add("reviewId=" + reviewId)
        .toString();
  }
}
