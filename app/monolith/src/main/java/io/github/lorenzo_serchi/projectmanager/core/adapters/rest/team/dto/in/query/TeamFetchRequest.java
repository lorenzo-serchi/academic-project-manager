/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TeamFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the team.", required = true)
        String teamId,
    @Valid @BeanParam TeamFetchOptionsDto fetchOptions) {

  public static @Nonnull TeamFetchRequest ofDefault(@Nonnull String teamId) {
    return new TeamFetchRequest(teamId, TeamFetchOptionsDto.ofDefault());
  }
}
