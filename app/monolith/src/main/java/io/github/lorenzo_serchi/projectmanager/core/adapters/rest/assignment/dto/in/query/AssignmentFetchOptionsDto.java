/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query;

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
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelSortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberSortRuleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record AssignmentFetchOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the assignment. By default, none are included.")
        Set<AssignmentFetchOptionalFieldDto> fieldsToInclude,
    @QueryParam("sort_advisors")
        @Parameter(
            description =
                "Sorting rules to apply to the advisors of the assignment. Latest value is chosen for a"
                    + " sort field, if multiple exist. Order of application is also determined by the"
                    + " latest occurrence.")
        List<@Valid SpaceMemberSortRuleDto> advisorsSortRules,
    @QueryParam("advisors_limit")
        @Parameter(description = "Limit to the number of advisors included.")
        @DefaultValue(DEFAULT_ADVISORS_LIMIT_STRING)
        @PositiveOrZero(message = "{assignment.fetch.advisors_limit.non_negative}")
        @Max(
            value = QueryRepository.MAX_LIMIT,
            message = " {assignment.fetch.advisors_limit.too_big}")
        Integer advisorsLimit,
    @QueryParam("sort_labels")
        @Parameter(
            description =
                "Sorting rules to apply to the labels assigned to the task this is an assignment of."
                    + " Latest value is chosen for a sort field, if multiple exist. Order of"
                    + " application is also determined by the latest occurrence.")
        List<@Valid LabelSortRuleDto> labelsSortRules,
    @QueryParam("labels_limit")
        @Parameter(description = "Limit to the number of labels included.")
        @DefaultValue(DEFAULT_LABELS_LIMIT_STRING)
        @PositiveOrZero(message = "{assignment.fetch.labels_limit.non_negative}")
        @Max(
            value = QueryRepository.MAX_LIMIT,
            message = " {assignment.fetch.labels_limit.too_big}")
        Integer labelsLimit) {

  static final String DEFAULT_ADVISORS_LIMIT_STRING = "20";
  static final String DEFAULT_LABELS_LIMIT_STRING = "20";
  static final int DEFAULT_ADVISORS_LIMIT;
  static final int DEFAULT_LABELS_LIMIT;

  static {
    DEFAULT_ADVISORS_LIMIT =
        Validate.that(
                Integer.parseInt(DEFAULT_ADVISORS_LIMIT_STRING), "DEFAULT_ROOT_MESSAGES_LIMIT")
            .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
            .get();
    DEFAULT_LABELS_LIMIT =
        Validate.that(Integer.parseInt(DEFAULT_LABELS_LIMIT_STRING), "DEFAULT_LABELS_LIMIT")
            .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
            .get();
  }

  public static @Nonnull AssignmentFetchOptionsDto ofDefault() {
    return new AssignmentFetchOptionsDto(
        emptySet(), emptyList(), DEFAULT_ADVISORS_LIMIT, emptyList(), DEFAULT_LABELS_LIMIT);
  }
}
