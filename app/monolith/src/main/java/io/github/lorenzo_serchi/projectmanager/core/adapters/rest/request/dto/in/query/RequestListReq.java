/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.RequestTypeDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestStatusDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record RequestListReq(
    @QueryParam("requester_name_contains")
        @Parameter(
            description =
                "Name concatenated (with a space) with the surname of the requester must contain the given substring.")
        @Nullable
        String requesterFullNameContains,
    @QueryParam("space_id_in")
        @Parameter(description = "Identifiers of the spaces that the requests must belong to.")
        Set<String> spaceIds,
    @QueryParam("target_team_id")
        @Parameter(
            description =
                "Target identifier of the team, object of the request. Applies to requests of type: "
                    + RequestTypeDto.TEAM_JOIN_KEY)
        @Nullable
        String targetTeamId,
    @QueryParam("target_task_id")
        @Parameter(
            description =
                "Target identifier of the task, object of the request. Applies to requests of type: "
                    + RequestTypeDto.TASK_ASSIGNMENT_KEY)
        @Nullable
        String targetTaskId,
    @QueryParam("reviewer")
        @Parameter(description = "Whether the authenticated user must be the reviewer.")
        @Nullable
        Boolean reviewer,
    @QueryParam("requester")
        @Parameter(description = "Whether the authenticated user must be the requester.")
        @Nullable
        Boolean requester,
    @QueryParam("created_before")
        @Parameter(
            description = "Date (exclusive) before which the requests must have been created.")
        @Nullable
        Instant createdBefore,
    @QueryParam("created_after")
        @Parameter(
            description = "Date (inclusive) after which the requests must have been created.")
        @Nullable
        Instant createdAfterOrAt,
    @QueryParam("type_in")
        @Parameter(description = "Type of the request must be in the given ones.")
        Set<RequestTypeDto> types,
    @QueryParam("status") @Parameter(description = "Status of the request.") @Nullable
        RequestStatusDto status,
    @QueryParam("reviewed")
        @Parameter(description = "Whether the request has been reviewed.")
        @Nullable
        Boolean reviewed,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the items. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<@Valid RequestSortRuleDto> sortRules,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
