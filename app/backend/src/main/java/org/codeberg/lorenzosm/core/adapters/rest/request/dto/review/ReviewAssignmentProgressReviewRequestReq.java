/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.review;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.codeberg.lorenzosm.core.application.dto.request.RequestReviewDecisionTypeDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.AssignmentProgressReviewRequestDto;
import org.codeberg.lorenzosm.core.domain.model.progressreview.ProgressReviewMessage;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentProgressReviewRequestReviewCreation",
    description =
        "Payload to review a request made for an assignment progress review. Type (case-sensitive) is: "
            + AssignmentProgressReviewRequestDto.TYPE)
@JsonTypeName(AssignmentProgressReviewRequestDto.TYPE)
public final class ReviewAssignmentProgressReviewRequestReq extends ReviewRequestReq {

  @Schema(
      description = "The progress review message for the assignment's current progress.",
      required = true)
  @NotBlank(message = "{request.assignment_progress_review.decision.progress_review_message.blank}")
  @Size(
      max = ProgressReviewMessage.MAX_TEXT_LENGTH,
      message = "{request.assignment_progress_review.decision.progress_review_message.too_long}")
  private final String progressReviewMessage;

  @Schema(description = "The updated progress of the assignment.", required = true)
  @NotNull(message = "{request.assignment_progress_review.decision.updated_progress.required}")
  private final Byte updatedProgress;

  @JsonCreator
  ReviewAssignmentProgressReviewRequestReq(
      RequestReviewDecisionTypeDto decisionType,
      String reasonOfDenial,
      String progressReviewMessage,
      Byte updatedProgress) {
    super(decisionType, reasonOfDenial);
    this.progressReviewMessage = progressReviewMessage;
    this.updatedProgress = updatedProgress;
  }

  public @Nonnull String progressReviewMessage() {
    return progressReviewMessage;
  }

  public byte updatedProgress() {
    return updatedProgress;
  }
}
