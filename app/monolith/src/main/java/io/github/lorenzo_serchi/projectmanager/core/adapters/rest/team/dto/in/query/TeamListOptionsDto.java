/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.query;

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

public record TeamListOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each team. By default, none are included.")
        Set<TeamListOptionalFieldDto> fieldsToInclude,
    @QueryParam("members_limit")
        @Parameter(description = "Limit to the number of members included.")
        @PositiveOrZero(message = "{team.list.members_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {team.list.members_limit.too_big}")
        @DefaultValue(DEFAULT_MEMBERS_LIMIT_STRING)
        Integer teamMembersLimit,
    @QueryParam("sort_members")
        @Parameter(
            description =
                "Sorting rules to apply to the members (if included). Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<@Valid TeamMemberSortRuleDto> teamMembersSortRules) {

  private static final String DEFAULT_MEMBERS_LIMIT_STRING = "10";

  static {
    Validate.that(Integer.parseInt(DEFAULT_MEMBERS_LIMIT_STRING), "DEFAULT_MEMBERS_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
  }
}
