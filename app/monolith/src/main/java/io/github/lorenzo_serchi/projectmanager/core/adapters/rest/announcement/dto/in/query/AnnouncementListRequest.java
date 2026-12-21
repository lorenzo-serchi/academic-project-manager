/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record AnnouncementListRequest(
    @QueryParam("space_id")
        @Parameter(description = "Identifier of the space that the announcements must belong to.")
        @Nullable
        String spaceId,
    @QueryParam("title_contains")
        @Parameter(
            description =
                "Title of the announcements must contain the given substring. Filtering is case-insensitive.")
        @Nullable
        String titleContains,
    @QueryParam("message_contains")
        @Parameter(
            description =
                "Message of the announcements must contain the given substring. Filtering is case-insensitive.")
        @Nullable
        String messageContains,
    @QueryParam("created_after_or_at")
        @Parameter(
            description = "Date (inclusive) after which the announcements must have been created.")
        @Nullable
        Instant createdAfterOrAt,
    @QueryParam("created_before")
        @Parameter(
            description = "Date (exclusive) before which the announcements must have been created.")
        @Nullable
        Instant createdBefore,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the announcements. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<@Valid AnnouncementSortRuleDto> sortRules,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {
  public static final String SPACE_ID_KEY = "space_id";
}
