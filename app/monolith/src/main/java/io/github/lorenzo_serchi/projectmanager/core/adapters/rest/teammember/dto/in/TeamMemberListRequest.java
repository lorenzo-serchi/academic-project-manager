/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TeamMemberListRequest(
    @QueryParam("team_id_in")
        @Parameter(description = "Identifiers of the teams that the team members must belong to.")
        Set<String> teamIds,
    @QueryParam("joined_before")
        @Parameter(
            description =
                "Date (exclusive) before which the team members must have joined the team.")
        @Nullable
        Instant joinedBefore,
    @QueryParam("joined_after")
        @Parameter(
            description =
                "Date (inclusive) after which the team members must have joined the team.")
        @Nullable
        Instant joinedAfterOrAt,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the team members. Latest value is chosen for a sort"
                    + " field, if multiple exist. Order of application is also determined by the"
                    + "latest occurrence.")
        List<@Valid TeamMemberSortRuleDto> sortRules,
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each team member. By default, none are included.")
        Set<TeamMemberListOptionalFieldDto> fieldsToInclude,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
