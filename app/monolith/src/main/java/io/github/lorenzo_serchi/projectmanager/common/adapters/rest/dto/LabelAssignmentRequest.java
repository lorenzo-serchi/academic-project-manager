/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record LabelAssignmentRequest(
    @Parameter(description = "Identifier of the label to assign.")
        @NotBlank(message = "{label_assignment.label_id.blank}")
        @Nonnull
        String labelId) {}
