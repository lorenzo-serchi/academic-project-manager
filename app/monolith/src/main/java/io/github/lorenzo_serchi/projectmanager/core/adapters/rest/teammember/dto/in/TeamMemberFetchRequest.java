/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TeamMemberFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the team member.", required = true)
        String teamMemberId,
    @Valid @BeanParam TeamMemberFetchOptionsDto fetchOptions) {

  public static @Nonnull TeamMemberFetchRequest ofDefault(@Nonnull String teamMemberId) {
    return new TeamMemberFetchRequest(teamMemberId, TeamMemberFetchOptionsDto.ofDefault());
  }
}
