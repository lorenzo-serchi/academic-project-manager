/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import static org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventFactory.assignmentProgressReviewRequested;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress_;
import org.codeberg.lorenzosm.core.domain.model.progressreview.ProgressReviewMessage;
import org.codeberg.lorenzosm.core.domain.model.progressreview.ProgressReviewMessage_;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

@Entity
public class AssignmentProgressReviewRequest extends Request {

  @Embedded private @NotNull AssignmentId assignmentId;

  @Embedded
  @AttributeOverride(
      name = ProgressReviewMessage_.MESSAGE_TEXT,
      column =
          @Column(name = "progress_review_message", length = ProgressReviewMessage.MAX_TEXT_LENGTH))
  private ProgressReviewMessage reviewMessage;

  @Embedded
  @AttributeOverride(
      name = AssignmentProgress_.PERCENTAGE,
      column = @Column(name = "updated_progress"))
  private AssignmentProgress updatedProgress;

  protected AssignmentProgressReviewRequest() {}

  private AssignmentProgressReviewRequest(
      @Nonnull RequestId requestId,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull AssignmentId assignmentId) {
    super(requestId, RequestType.ASSIGNMENT_PROGRESS_REVIEW, space, message, requester);
    this.assignmentId = assignmentId;
  }

  public static @Nonnull AssignmentProgressReviewRequest of(
      @Nonnull RequestId requestId,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull AssignmentId assignmentId) {
    final AssignmentProgressReviewRequest request =
        new AssignmentProgressReviewRequest(requestId, space, message, requester, assignmentId);
    request.raiseEvent(
        assignmentProgressReviewRequested(
            requestId,
            space.getSpaceId(),
            space.getName(),
            message,
            requester.getUserId(),
            assignmentId));
    return request;
  }

  public @Nonnull AssignmentId getAssignmentId() {
    return assignmentId;
  }

  public @Nullable ProgressReviewMessage getProgressReviewMessage() {
    return reviewMessage;
  }

  public @Nullable AssignmentProgress getUpdatedProgress() {
    return updatedProgress;
  }

  public void accept(
      @Nonnull SpaceMember reviewer,
      @Nonnull ProgressReviewMessage reviewMessage,
      @Nonnull AssignmentProgress progress) {
    super.accept(reviewer);
    this.reviewMessage = reviewMessage;
    this.updatedProgress = progress;
  }
}
