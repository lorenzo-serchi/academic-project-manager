/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record SpaceListRequest(
    @QueryParam("text_search_query")
        @Parameter(
            description =
                "Text search query used to filter, rank, and order results by. Takes precedence on"
                    + " any other sort rule. The returned description summary is a headline with"
                    + " relevant text highlighted. The headline is made up of at most '"
                    + SpaceListOptionsDto.MAX_FRAGMENTS_KEY
                    + "' fragments, each with ["
                    + SpaceListOptionsDto.MIN_WORDS_KEY
                    + ", "
                    + SpaceListOptionsDto.MAX_WORDS_KEY
                    + "] words.")
        @Nullable
        String textSearchQuery,
    @QueryParam("name_contains")
        @Parameter(
            description =
                "Name of the spaces must contain the given substring. Filtering is case-insensitive.")
        @Nullable
        String nameContains,
    @QueryParam("created_before")
        @Parameter(description = "Date (exclusive) before which the spaces must have been created.")
        @Nullable
        Instant createdBefore,
    @QueryParam("created_after")
        @Parameter(description = "Date (inclusive) after which the spaces must have been created.")
        @Nullable
        Instant createdAfterOrAt,
    @QueryParam("organizer_user_id_in")
        @Parameter(
            description =
                "List of user identifiers that organizers of the spaces must have their identifier included in.")
        Set<String> organizerUserIdIn,
    @QueryParam(MEMBER_KEY)
        @Parameter(
            description = "Only spaces in which the authenticated user is a member of are listed.")
        @Nullable
        Boolean requesterIsMember,
    @QueryParam("locked")
        @Parameter(description = "Determines if the spaces must be locked.")
        @Nullable
        Boolean locked,
    @QueryParam(DISCOVERABLE_KEY)
        @Parameter(description = "Determines if the spaces must be discoverable.")
        @Nullable
        Boolean discoverable,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the spaces. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the "
                    + "latest occurrence.")
        List<@Valid SpaceSortRuleDto> sortRules,
    @Valid @BeanParam SpaceListOptionsDto listOptions,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {
  public static final String DISCOVERABLE_KEY = "discoverable";
  public static final String MEMBER_KEY = "member";
}
