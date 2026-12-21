/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.QueryParam;
import java.util.Set;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TeamMemberFetchOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the team member. By default, none are included.")
        Set<TeamMemberFetchOptionalFieldDto> fieldsToInclude) {

  public static @Nonnull TeamMemberFetchOptionsDto ofDefault() {
    return new TeamMemberFetchOptionsDto(emptySet());
  }
}
