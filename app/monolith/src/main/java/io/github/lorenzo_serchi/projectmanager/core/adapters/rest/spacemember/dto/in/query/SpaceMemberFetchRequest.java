/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record SpaceMemberFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the space member.", required = true)
        String spaceMemberId,
    @Valid @BeanParam SpaceMemberFetchOptionsDto fetchOptions) {

  public static @Nonnull SpaceMemberFetchRequest ofDefault(@Nonnull String spaceMemberId) {
    return new SpaceMemberFetchRequest(spaceMemberId, SpaceMemberFetchOptionsDto.ofDefault());
  }
}
