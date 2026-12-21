/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record ResourceFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the resource.", required = true)
        String resourceId,
    @Valid @BeanParam ResourceFetchOptionsDto fetchOptions) {

  public static @Nonnull ResourceFetchRequest ofDefault(@Nonnull String resourceId) {
    return new ResourceFetchRequest(resourceId, ResourceFetchOptionsDto.ofDefault());
  }
}
