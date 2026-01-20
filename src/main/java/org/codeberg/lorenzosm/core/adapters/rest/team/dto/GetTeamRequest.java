/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.team.dto;


import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "TeamQuery", description = "Query to fetch a team.")
public record GetTeamRequest(

    @PathParam("id")
    @Parameter(description = "Identifier of the team.", required = true)
    @NotEmpty(message = "{team.get.team_id.blank}")
    @Nonnull String teamId) {}
