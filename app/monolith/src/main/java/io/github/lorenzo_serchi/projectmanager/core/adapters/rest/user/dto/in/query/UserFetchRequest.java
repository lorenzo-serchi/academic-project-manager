/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record UserFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the user.", required = true)
        String userId,
    @Valid @BeanParam UserFetchOptionsDto fetchOptions) {

  public static @Nonnull UserFetchRequest ofDefault(@Nonnull String userId) {
    return new UserFetchRequest(userId, UserFetchOptionsDto.ofDefault());
  }
}
