/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ResourceCommentCreation", description = "Payload to create a comment.")
public record ResourceCommentCreationRequest(
    @Schema(description = "Identifier of the resource.", required = true)
        @NotBlank(message = "{comment.creation.resource_id.blank}")
        String resourceId,
    @Schema(description = "Text of the comment.", required = true)
        @NotBlank(message = "{comment.creation.text.blank}")
        @Size(max = ResourceCommentText.MAX_LENGTH, message = "{comment.creation.text.too_long}")
        String text) {}
