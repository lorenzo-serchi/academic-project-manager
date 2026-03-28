/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.team.dto;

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

@Schema(name = "TeamsQuery", description = "Query to list teams.")
public record ListTeamsRequest(

    @QueryParam("space_id_in")
    @Parameter(description = "Identifiers of the spaces that the teams must belong to.")
    @Nonnull Set<String> spaceIds,

    @QueryParam("member_name_contains")
    @Parameter(
        description = "Full name of at least one team member must contain the given substring.")
    @Nullable String memberFullNameContains,

    @QueryParam("created_after")
    @Parameter(description = "Date (inclusive) after which the team must have been created.")
    @Nullable Instant createdAfterOrAt,

    @QueryParam("created_before")
    @Parameter(description = "Date (exclusive) before which the team must have been created.")
    @Nullable Instant createdBefore,

    @QueryParam("member")
    @Parameter(
        description = "Only teams in which the authenticated user is a member are listed.")
    @Nullable Boolean requesterIsMember,

    @QueryParam("leader")
    @Parameter(
        description = "Only teams in which the authenticated user is the leader are listed.")
    @Nullable Boolean requesterIsLeader,

    @QueryParam("verified")
    @Parameter(
        description = "Only verified teams are listed.")
    @Nullable Boolean verified,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<TeamSortRuleDto> sortRules,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
