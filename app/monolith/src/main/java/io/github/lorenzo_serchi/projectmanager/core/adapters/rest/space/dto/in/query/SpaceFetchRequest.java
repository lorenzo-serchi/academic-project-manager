/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record SpaceFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the space.", required = true)
        String spaceId,
    @Valid @BeanParam SpaceFetchOptionsDto fetchOptions) {

  public static @Nonnull SpaceFetchRequest ofDefault(@Nonnull String spaceId) {
    return new SpaceFetchRequest(spaceId, SpaceFetchOptionsDto.ofDefault());
  }
}
