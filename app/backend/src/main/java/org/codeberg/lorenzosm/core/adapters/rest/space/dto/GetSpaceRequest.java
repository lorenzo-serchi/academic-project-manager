/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.space.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "SpaceQuery", description = "Query to fetch a space.")
public record GetSpaceRequest(

    @PathParam("id")
    @Parameter(description = "Identifier of the space.", required = true)
    @NotEmpty(message = "{space.get.space_id.blank}")
    @Nonnull String spaceId) {}
