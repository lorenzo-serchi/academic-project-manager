/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "AssignTaskLabelPayload")
public record AddTaskLabelToTaskRequest(
    @Schema(description = "Identifier of the label to assign to the task.")
        @NotBlank(message = "{task.add_label.label_id.blank}")
        @Nonnull
        String labelId) {}
