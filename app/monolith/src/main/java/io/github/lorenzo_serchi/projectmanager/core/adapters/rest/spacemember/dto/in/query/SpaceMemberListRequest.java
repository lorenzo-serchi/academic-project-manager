/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceRoleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record SpaceMemberListRequest(
    @QueryParam("full_name_contains")
        @Parameter(
            description =
                "Name concatenated (with a space) with the surname of the space member must contain"
                    + " the given substring (case-insensitive).")
        @Nullable
        String fullNameContains,
    @QueryParam("space_role")
        @Parameter(description = "Role that the space members must have.")
        @Nullable
        SpaceRoleDto role,
    @QueryParam("space_id_in")
        @Parameter(description = "Identifiers of the spaces that the space members must belong to.")
        Set<String> spaceIds,
    @QueryParam("available_active_advisories_gte")
        @Parameter(
            description = "Number of tasks that the space member is available to advise for.")
        @Nullable
        Integer availableActiveAdvisoriesGreaterThanOrEqualTo,
    @QueryParam("joined_before")
        @Parameter(
            description =
                "Date (exclusive) before which the space members must have joined the space.")
        @Nullable
        Instant joinedBefore,
    @QueryParam("joined_after")
        @Parameter(
            description =
                "Date (inclusive) after which the space members must have joined the space.")
        @Nullable
        Instant joinedAfterOrAt,
    @QueryParam("has_left")
        @Parameter(description = "Whether the space member has left the space.")
        @Nullable
        Boolean hasLeft,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the space members. Latest value is chosen for a sort"
                    + " field, if multiple exist. Order of application is also determined by the"
                    + " latest occurrence.")
        List<@Valid SpaceMemberSortRuleDto> sortRules,
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each space member. By default, none are"
                    + " included.")
        Set<SpaceMemberListOptionalFieldDto> fieldsToInclude,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
