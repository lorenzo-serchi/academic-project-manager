/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.label.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.codeberg.lorenzosm.core.domain.model.label.LabelDescription;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "LabelCreation", description = "Payload to create a label.")
public record CreateLabelRequest(
    @Schema(description = "Identifier of the space to create the label in.", required = true)
        @NotBlank(message = "{label.create.space_id.blank}")
        @Nonnull
        String spaceId,
    @Schema(description = "Name of the label.", required = true)
        @NotBlank(message = "{label.create.name.blank}")
        @Size(max = LabelName.MAX_TEXT_LENGTH, message = "{label.create.name.too_long}")
        @Nonnull
        String name,
    @Schema(description = "Description of the label.")
        @Size(
            max = LabelDescription.MAX_TEXT_LENGTH,
            message = "{label.create.description.too_long}")
        @Nullable
        String description,
    @Schema(description = "Color of the label in ARGB format (e.g., #879072A8). Case insensitive.")
        @Nullable
        String colorArgb,
    @Schema(description = "Identifier of the parent label.") @Nullable String parentLabelId) {}
