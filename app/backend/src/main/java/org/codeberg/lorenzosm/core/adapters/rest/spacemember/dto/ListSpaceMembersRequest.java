/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceRoleDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "SpacesQuery", description = "Query to list space members.")
public record ListSpaceMembersRequest(

    @QueryParam("full_name_contains")
    @Parameter(
        description =
            "Name concatenated (with a space) with the surname of the space member must contain the given substring.")
    @Nullable String fullNameContains,

    @QueryParam("space_role")
    @Parameter(description = "Role that the space members must have.")
    @Nullable SpaceRoleDto role,

    @QueryParam("space_id_in")
    @Parameter(description = "Identifiers of the spaces that the space members must belong to.")
    @Nonnull Set<String> spaceIds,

    @QueryParam("available_advisable_tasks")
    @Parameter(
        description = "Number of tasks that the space member is available to advise for.")
    @Nullable Integer availableAdvisableTasksCount,

    @QueryParam("joined_before")
    @Parameter(
        description =
            "Date (exclusive) before which the space members must have joined the space.")
    @Nullable Instant joinedBefore,

    @QueryParam("joined_after")
    @Parameter(
        description =
            "Date (inclusive) after which the space members must have joined the space.")
    @Nullable Instant joinedAfterOrAt,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<SpaceMemberSortRuleDto> sortRules,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
