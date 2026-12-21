/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentProgressReviewRequestCreation",
    description =
        "Payload to create a request for a review of the progress of the assignment. Directed to "
            + "the space organizer. Type (case-sensitive) is: "
            + RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW_KEY)
@JsonTypeName(RequestTypeDto.ASSIGNMENT_PROGRESS_REVIEW_KEY)
public final class AssignmentProgressReviewRequestCreationReq extends RequestCreationReq {

  @Schema(description = "Identifier of the assignment.", required = true)
  @NotBlank(message = "{request.assignment_progress_review.creation.assignment_id.blank}")
  private final String assignmentId;

  @JsonCreator
  public AssignmentProgressReviewRequestCreationReq(
      @Nonnull String message, @Nonnull String assignmentId) {
    super(message);
    this.assignmentId = assignmentId;
  }

  public @Nonnull String assignmentId() {
    return Objects.requireNonNull(assignmentId);
  }
}
