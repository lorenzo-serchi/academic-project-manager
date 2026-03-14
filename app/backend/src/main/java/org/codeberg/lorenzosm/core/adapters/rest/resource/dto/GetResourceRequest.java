/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "ResourceQuery", description = "Query to fetch information about a resource.")
public record GetResourceRequest(

    @PathParam("id")
    @Parameter(description = "Identifier of the resource.", required = true)
    @NotEmpty(message = "{resource.get.resource_id.blank}")
    @Nonnull String resourceId,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the children resources. Latest value is "
                + "chosen for a sort field, if multiple exist. Order of application is also determined by "
                + "the latest occurrence.")
    @Nonnull List<ResourceSortRuleDto> sortRules) {}
