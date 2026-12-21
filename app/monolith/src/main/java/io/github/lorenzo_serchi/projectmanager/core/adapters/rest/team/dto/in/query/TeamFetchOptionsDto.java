/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.query;

import static java.util.Collections.emptyList;
import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberSortRuleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TeamFetchOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the team. By default, none are included.")
        Set<TeamFetchOptionalFieldDto> fieldsToInclude,
    @QueryParam("team_members_limit")
        @Parameter(description = "Limit to the number of team members included.")
        @PositiveOrZero(message = "{team.fetch.team_members_limit.non_negative}")
        @DefaultValue(DEFAULT_TEAM_MEMBERS_LIMIT_STRING)
        @Max(
            value = QueryRepository.MAX_LIMIT,
            message = " {team.fetch.team_members_limit.too_big}")
        Integer teamMembersLimit,
    @QueryParam("sort_team_members")
        @Parameter(
            description =
                "Sorting rules to apply to the members (if included). Latest value is chosen for a"
                    + " sort field, if multiple exist. Order of application is also determined by"
                    + " the latest occurrence.")
        List<@Valid TeamMemberSortRuleDto> teamMembersSortRules) {

  private static final String DEFAULT_TEAM_MEMBERS_LIMIT_STRING = "20";
  private static final int DEFAULT_TEAM_MEMBERS_LIMIT;

  static {
    DEFAULT_TEAM_MEMBERS_LIMIT =
        Validate.that(
                Integer.parseInt(DEFAULT_TEAM_MEMBERS_LIMIT_STRING), "DEFAULT_TEAM_MEMBERS_LIMIT")
            .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
            .get();
  }

  public TeamFetchOptionsDto {
    if (teamMembersLimit == null) {
      teamMembersLimit = DEFAULT_TEAM_MEMBERS_LIMIT;
    }
  }

  public static @Nonnull TeamFetchOptionsDto ofDefault() {
    return new TeamFetchOptionsDto(emptySet(), DEFAULT_TEAM_MEMBERS_LIMIT, emptyList());
  }
}
