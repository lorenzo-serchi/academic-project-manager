/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.announcement.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "AnnouncementsQuery", description = "Query to list announcements.")
public record ListAnnouncementsRequest(

    @QueryParam("space_id")
    @Parameter(description = "Identifier of the space that the announcements must belong to.")
    @Nullable String spaceId,

    @QueryParam("title_contains")
    @Parameter(
        description =
            "Title of the announcements must contain the given substring. Filtering is case-insensitive.")
    @Nullable String titleContains,

    @QueryParam("message_contains")
    @Parameter(
        description =
            "Message of the announcements must contain the given substring. Filtering is case-insensitive.")
    @Nullable String messageContains,

    @QueryParam("created_after")
    @Parameter(
        description = "Date (inclusive) after which the announcements must have been created.")
    @Nullable Instant createdAfterOrAt,

    @QueryParam("created_before")
    @Parameter(
        description = "Date (exclusive) before which the announcements must have been created.")
    @Nullable Instant createdBefore,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<AnnouncementSortRuleDto> sortRules,

    @BeanParam
    @Valid
    @Nonnull PaginationRequest paginationRequest) {}
