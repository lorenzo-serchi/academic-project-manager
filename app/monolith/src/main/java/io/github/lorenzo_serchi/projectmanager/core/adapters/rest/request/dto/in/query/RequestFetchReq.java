/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record RequestFetchReq(
    @PathParam("id") @Parameter(description = "Identifier of the request.", required = true)
        String requestId,
    @Valid @BeanParam RequestFetchOptionsDto fetchOptions) {

  public static @Nonnull RequestFetchReq ofDefault(@Nonnull String requestId) {
    return new RequestFetchReq(requestId, RequestFetchOptionsDto.ofDefault());
  }
}
