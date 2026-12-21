/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelSortRuleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record ResourceListOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each resource. By default, none are included.")
        Set<ResourceListOptionalFieldDto> fieldsToInclude,
    @QueryParam("sort_labels")
        @Parameter(
            description =
                "Sorting rules to apply to the labels of the resource (if included). Latest value is"
                    + " chosen for a sort field, if multiple exist. Order of application is also "
                    + " determined by the latest occurrence.")
        List<LabelSortRuleDto> labelsSortRules,
    @QueryParam("labels_limit")
        @Parameter(description = "Limit to the number of labels included.")
        @PositiveOrZero(message = "{resource.list.labels_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {resource.list.labels_limit.too_big}")
        @DefaultValue(DEFAULT_LABELS_LIMIT_STRING)
        Integer labelsLimit,
    @QueryParam("ancestors_limit")
        @Parameter(description = "Limit to the number of ancestors included.")
        @PositiveOrZero(message = "{resource.list.ancestors_limit.non_negative}")
        @Max(
            value = QueryRepository.MAX_LIMIT,
            message = " {resource.list.ancestors_limit.too_big}")
        @DefaultValue(DEFAULT_ANCESTORS_LIMIT_STRING)
        Integer ancestorsLimit,
    @QueryParam("children_limit")
        @Parameter(description = "Limit to the number of children included for each resource.")
        @DefaultValue(DEFAULT_CHILDREN_LIMIT_STRING)
        @PositiveOrZero(message = "{resource.list.children_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {resource.list.children_limit.too_big}")
        Integer childrenLimit) {

  private static final String DEFAULT_LABELS_LIMIT_STRING = "10";
  private static final String DEFAULT_ANCESTORS_LIMIT_STRING = "5";
  private static final String DEFAULT_CHILDREN_LIMIT_STRING = "10";

  static {
    Validate.that(Integer.parseInt(DEFAULT_LABELS_LIMIT_STRING), "DEFAULT_LABELS_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
    Validate.that(Integer.parseInt(DEFAULT_ANCESTORS_LIMIT_STRING), "DEFAULT_ANCESTORS_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
    Validate.that(Integer.parseInt(DEFAULT_CHILDREN_LIMIT_STRING), "DEFAULT_CHILDREN_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
  }
}
