/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelSortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberSortRuleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record AssignmentListOptionsDto(
    // TODO [api] add headline options for the assignment's task statement
    @QueryParam("sort_labels")
        @Parameter(
            description =
                "Sorting rules to apply to the labels of the task of the assignment (if included). "
                    + " Latest value is chosen for a sort field, if multiple exist. Order of"
                    + " application is also determined by the latest occurrence.")
        List<LabelSortRuleDto> labelsSortRules,
    @QueryParam("labels_limit")
        @Parameter(description = "Limit to the number of labels included.")
        @PositiveOrZero(message = "{assignment.list.labels_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {assignment.list.labels_limit.too_big}")
        @DefaultValue(DEFAULT_LABELS_LIMIT_STRING)
        Integer labelsLimit,
    @QueryParam("sort_advisors")
        @Parameter(
            description =
                "Sorting rules to apply to the advisors of the assignment (if included). Latest "
                    + " value is chosen for a sort field, if multiple exist. Order of application "
                    + " is also determined by the latest occurrence.")
        List<SpaceMemberSortRuleDto> advisorsSortRules,
    @QueryParam("advisors_limit")
        @Parameter(description = "Limit to the number of advisors included.")
        @PositiveOrZero(message = "{assignment.list.advisors_limit.non_negative}")
        @Max(
            value = QueryRepository.MAX_LIMIT,
            message = " {assignment.list.advisors_limit.too_big}")
        @DefaultValue(DEFAULT_ADVISORS_LIMIT_STRING)
        Integer advisorsLimit,
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each assignment. By default, none are included.")
        Set<AssignmentListOptionalFieldDto> fieldsToInclude) {

  private static final String DEFAULT_LABELS_LIMIT_STRING = "10";
  private static final String DEFAULT_ADVISORS_LIMIT_STRING = "10";
}
