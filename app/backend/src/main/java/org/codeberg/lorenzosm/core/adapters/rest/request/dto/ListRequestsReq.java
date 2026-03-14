/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.codeberg.lorenzosm.core.application.dto.request.RequestTypeDto;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestStatusDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "RequestsQuery", description = "Query to list requests.")
public record ListRequestsReq(

    @QueryParam("requester_name_contains")
    @Parameter(
        description =
            "Name concatenated (with a space) with the surname of the requester must contain the given substring.")
    @Nullable String requesterFullNameContains,

    @QueryParam("space_id_in")
    @Parameter(description = "Identifiers of the spaces that the requests must belong to.")
    @Nonnull Set<String> spaceIds,

    @QueryParam("reviewer")
    @Parameter(description = "Whether the authenticated user must be the reviewer.")
    @Nullable Boolean reviewer,

    @QueryParam("requester")
    @Parameter(description = "Whether the authenticated user must be the requester.")
    @Nullable Boolean requester,

    @QueryParam("created_before")
    @Parameter(
        description = "Date (exclusive) before which the requests must have been created.")
    @Nullable Instant createdBefore,

    @QueryParam("created_after")
    @Parameter(
        description = "Date (inclusive) after which the requests must have been created.")
    @Nullable Instant createdAfterOrAt,

    @QueryParam("type")
    @Parameter(description = "Type of the request.")
    @Nullable RequestTypeDto type,

    @QueryParam("status")
    @Parameter(description = "Status of the request.")
    @Nullable RequestStatusDto status,

    @QueryParam("reviewed")
    @Parameter(description = "Whether the request has been reviewed.")
    @Nullable Boolean reviewed,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<RequestSortRuleDto> sortRules,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
