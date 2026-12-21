/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestReviewDecisionTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(
    name = "AssignmentProgressReviewRequestReviewCreation",
    description =
        "Payload to review a request made for an assignment progress review. Type (case-sensitive) is: "
            + RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW_KEY)
@JsonTypeName(RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW_KEY)
public final class ReviewAssignmentProgressRequestReviewReq extends RequestReviewReq {

  @Parameter(
      description = "The progress review message for the assignment's current progress.",
      required = true)
  @NotBlank(message = "{request.assignment_progress_review.decision.progress_review_message.blank}")
  @Size(
      max = ProgressReviewMessage.MAX_LENGTH,
      message = "{request.assignment_progress_review.decision.progress_review_message.too_long}")
  private final String progressReviewMessage;

  @Parameter(description = "The updated progress of the assignment.", required = true)
  @NotNull(message = "{request.assignment_progress_review.decision.updated_progress.required}")
  private final Byte updatedProgress;

  @JsonCreator
  ReviewAssignmentProgressRequestReviewReq(
      @Nonnull RequestReviewDecisionTypeDto decisionType,
      @Nullable String reasonOfDenial,
      @Nonnull String progressReviewMessage,
      @Nonnull Byte updatedProgress) {
    super(decisionType, reasonOfDenial);
    this.progressReviewMessage = progressReviewMessage;
    this.updatedProgress = updatedProgress;
  }

  public @Nonnull String progressReviewMessage() {
    return Objects.requireNonNull(progressReviewMessage);
  }

  public byte updatedProgress() {
    return updatedProgress;
  }
}
