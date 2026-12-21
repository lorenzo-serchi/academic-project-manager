/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.QueryParam;
import java.util.Set;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record RequestFetchOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the request. By default, none are included.")
        Set<RequestFetchOptionalFieldDto> fieldsToInclude) {

  public static @Nonnull RequestFetchOptionsDto ofDefault() {
    return new RequestFetchOptionsDto(emptySet());
  }
}
