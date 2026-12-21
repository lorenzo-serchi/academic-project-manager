/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEventFactory.assignmentProgressReviewRequested;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_ASSIGNMENT_PROGRESS_REVIEW_REQUEST_REVIEWED_AT_ASSIGNMENT_ID,
            columnNames = {"reviewed_at", "assignment_id"}))
public class AssignmentProgressReviewRequest extends Request {

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Assignment assignment;

  @OneToOne(fetch = FetchType.LAZY)
  private AssignmentProgressReview progressReview;

  protected AssignmentProgressReviewRequest() {}

  private AssignmentProgressReviewRequest(
      @Nonnull RequestIdExt requestId,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Assignment assignment,
      @Nonnull Instant now) {
    super(
        requestId,
        RequestType.ASSIGNMENT_PROGRESS_REVIEW,
        assignment.getSpace(),
        message,
        requester,
        now);
    this.assignment = Objects.requireNonNull(assignment);
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull AssignmentProgressReviewRequest of(
      @Nonnull RequestIdExt requestId,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Assignment assignment,
      @Nonnull Instant now) {
    final AssignmentProgressReviewRequest request =
        new AssignmentProgressReviewRequest(requestId, message, requester, assignment, now);
    request.raiseEvent(assignmentProgressReviewRequested(request, now));
    return request;
  }

  public @Nonnull Assignment getAssignment() {
    return assignment;
  }

  public @Nullable AssignmentProgressReview getProgressReview() {
    return progressReview;
  }

  /** <strong>Performance note</strong>: {@code requester} is expected to be loaded. */
  public void accept(
      @Nonnull SpaceMember reviewer,
      @Nonnull AssignmentProgressReview progressReview,
      @Nonnull Instant now) {
    super.accept(reviewer, now);
    this.progressReview = progressReview;
  }

  public enum AssignmentProgressReviewRequestLoadableField implements EntityLoadableField {
    ASSIGNMENT_TASK,
    PROGRESS_REVIEW
  }
}
