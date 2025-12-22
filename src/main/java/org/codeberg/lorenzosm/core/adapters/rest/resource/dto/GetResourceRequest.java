/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(description = "Request to fetch information about a resource.")
public record GetResourceRequest (

  @PathParam("id")
  @Parameter(description = "Identifier of the resource.", required = true)
  @NotEmpty(message = "{resource.get.resource_id.blank}")
  @Nonnull String resourceId) {}
