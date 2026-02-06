/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import org.codeberg.lorenzosm.core.application.dto.request.out.AssignmentProgressReviewRequestDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentProgressReviewRequestCreation",
    description =
        "Payload to create a request for a review of the progress of the assignment. Directed to "
            + "the space organizer. Type (case-sensitive) is: "
            + AssignmentProgressReviewRequestDto.TYPE)
@JsonTypeName(AssignmentProgressReviewRequestDto.TYPE)
public final class CreateAssignmentProgressReviewRequestReq extends CreateRequestReq {

  @Schema(description = "Identifier of the assignment.", required = true)
  @NotBlank(message = "{request.assignment_progress_review.create.assignment_id.blank}")
  private final String assignmentId;

  @JsonCreator
  public CreateAssignmentProgressReviewRequestReq(
      @Nonnull String message, @Nonnull String assignmentId) {
    super(message);
    this.assignmentId = assignmentId;
  }

  public @Nonnull String assignmentId() {
    return assignmentId;
  }
}
