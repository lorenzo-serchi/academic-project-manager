/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "RequestQuery", description = "Query to fetch a request.")
public record GetRequestReq(

    @PathParam("id")
    @Parameter(description = "Identifier of the request.", required = true)
    @NotEmpty(message = "{request.get.request_id.blank}")
    @Nonnull String requestId) {}
