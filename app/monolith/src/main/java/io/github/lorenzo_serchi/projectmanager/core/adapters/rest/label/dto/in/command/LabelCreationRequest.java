/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "LabelCreation", description = "Payload to create a label.")
public record LabelCreationRequest(
    @Schema(description = "Identifier of the space to create the label in.", required = true)
        @NotBlank(message = "{label.creation.space_id.blank}")
        String spaceId,
    @Schema(description = "Name of the label.", required = true)
        @NotBlank(message = "{label.creation.name.blank}")
        @Size(max = LabelName.MAX_LENGTH, message = "{label.creation.name.too_long}")
        @Pattern(regexp = LabelName.ALLOWED_REGEX, message = "{label.creation.name.invalid}")
        String name,
    @Schema(description = "Description of the label.")
        @Size(max = LabelDescription.MAX_LENGTH, message = "{label.creation.description.too_long}")
        @NotBlank(message = "{label.creation.description.blank}")
        String description,
    @Schema(description = "Color of the label in RGB format (e.g., #879072). Case-insensitive.")
        String colorRgb,
    @Schema(description = "Identifier of the parent label.") String parentLabelId) {}
