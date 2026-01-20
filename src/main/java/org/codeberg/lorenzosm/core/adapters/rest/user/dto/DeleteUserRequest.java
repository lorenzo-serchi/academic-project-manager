/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.user.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "UserDeletion", description = "Request to delete a user.")
public record DeleteUserRequest(

    @Parameter(description = "Identifier of the user.", required = true)
    @PathParam("id")
    @NotEmpty(message = "{user.delete.user_id.blank}")
    @Nonnull String userId) {}
