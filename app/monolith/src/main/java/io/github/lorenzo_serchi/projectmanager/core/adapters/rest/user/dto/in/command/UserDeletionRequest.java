/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.command;

import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "UserDeletion", description = "Request to delete a user.")
public record UserDeletionRequest(
    @Schema(description = "Identifier of the user.", required = true)
        @PathParam("id")
        @NotEmpty(message = "{user.delete.user_id.blank}")
        String userId) {}
