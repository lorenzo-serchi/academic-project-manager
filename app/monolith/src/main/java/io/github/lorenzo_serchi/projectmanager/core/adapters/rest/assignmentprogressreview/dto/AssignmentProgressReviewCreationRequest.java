/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.ProgressReviewMessage;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentProgressReviewCreation",
    description = "Payload to create a progress review of an assignment.")
public record AssignmentProgressReviewCreationRequest(
    @Schema(
            description = "Identifier of the assignment to create progress review for.",
            required = true)
        @NotBlank(message = "{assignment_progress_review.creation.assignment_id.blank}")
        String assignmentId,
    @Schema(description = "Message of the review.", required = true)
        @NotBlank(message = "{assignment_progress_review.creation.message.blank}")
        @Max(
            value = ProgressReviewMessage.MAX_LENGTH,
            message = "{assignment_progress_review.creation.message.too_long}")
        String message,
    @Schema(description = "Updated assignment progress set with this review.", required = true)
        @Min(
            value = AssignmentProgress.MIN_PROGRESS_PERCENTAGE,
            message = "{assignment_progress_review.creation.updated_progress.too_low}")
        @Max(
            value = AssignmentProgress.MAX_PROGRESS_PERCENTAGE,
            message = "{assignment_progress_review.creation.updated_progress.too_high}")
        @NotNull(message = "{assignment_progerss_review.creation.updated_progress.required}")
        Byte updatedProgress) {}
