/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.space.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "SpacesQuery", description = "Query to list spaces.")
public record ListSpacesRequest(

    @QueryParam("text_search_query")
    @Parameter(
        description =
            "Text search query used to filter, rank, and order results by. Takes precedence on any other sort rule.")
    @Nullable String textSearchQuery,

    @QueryParam("name_contains")
    @Parameter(
        description =
            "Name of the spaces must contain the given substring. Filtering is case-insensitive.")
    @Nullable String nameContains,

    @QueryParam("created_before")
    @Parameter(description = "Date (exclusive) before which the spaces must have been created.")
    @Nullable Instant createdBefore,

    @QueryParam("created_after")
    @Parameter(description = "Date (inclusive) after which the spaces must have been created.")
    @Nullable Instant createdAfterOrAt,

    @QueryParam("organizer_id_in")
    @Parameter(
        description =
            "List of user identifiers that organizers of the spaces must have their identifier included in.")
    @Nonnull Set<String> organizerUserIdIn,

    @QueryParam("member")
    @Parameter(
        description = "Only spaces in which the authenticated user is a member of are listed.")
    @Nullable Boolean requesterIsMember,

    @QueryParam("locked")
    @Parameter(description = "Determines if the spaces must be locked.")
    @Nullable Boolean locked,

    @QueryParam("discoverable")
    @Parameter(description = "Determines if the spaces must be discoverable.")
    @Nullable Boolean discoverable,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<SpaceSortRuleDto> sortRules,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
