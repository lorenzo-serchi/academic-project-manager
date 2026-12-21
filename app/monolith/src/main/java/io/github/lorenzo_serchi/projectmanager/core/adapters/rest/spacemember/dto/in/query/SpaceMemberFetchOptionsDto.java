/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.QueryParam;
import java.util.Set;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record SpaceMemberFetchOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the space member. By default, none are included.")
        Set<SpaceMemberFetchOptionalFieldDto> fieldsToInclude) {

  public static @Nonnull SpaceMemberFetchOptionsDto ofDefault() {
    return new SpaceMemberFetchOptionsDto(emptySet());
  }
}
