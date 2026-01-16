/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.label.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "LabelQuery", description = "Query to fetch a label.")
public record GetLabelRequest(
    @PathParam("id")
        @Parameter(description = "Identifier of the label.", required = true)
        @NotEmpty(message = "{label.get.label_id.blank}")
        @Nonnull
        String labelId) {}
