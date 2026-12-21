/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query;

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
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record ResourceFetchOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the resource. By default, none are included.")
        Set<ResourceFetchOptionalFieldDto> fieldsToInclude,
    @QueryParam("sort_labels")
        @Parameter(
            description =
                "Sorting rules to apply to the labels assigned to the resource. Latest value is chosen"
                    + " for a sort field, if multiple exist. Order of application is also determined"
                    + " by the latest occurrence.")
        List<@Valid LabelSortRuleDto> labelsSortRules,
    @QueryParam("labels_limit")
        @Parameter(description = "Limit to the number of labels included.")
        @PositiveOrZero(message = "{resource.fetch.labels_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = "{resource.fetch.labels_limit.too_big}")
        @DefaultValue(DEFAULT_LABELS_LIMIT_STRING)
        Integer labelsLimit,
    @QueryParam("ancestors_limit")
        @Parameter(description = "Limit to the number of ancestors included.")
        @PositiveOrZero(message = "{resource.fetch.ancestors_limit.non_negative}")
        @Max(
            value = QueryRepository.MAX_LIMIT,
            message = "{resource.fetch.ancestors_limit.too_big}")
        @DefaultValue(DEFAULT_ANCESTORS_LIMIT_STRING)
        Integer ancestorsLimit,
    @QueryParam("sort_children")
        @Parameter(
            description =
                "Sorting rules to apply to the children of the resource (if included). Latest value is"
                    + " chosen for a sort field, if multiple exist. Order of application is also"
                    + " determined by the latest occurrence.")
        List<ResourceSortRuleDto> childrenSortRules,
    @QueryParam("children_limit")
        @Parameter(description = "Limit to the number of children included.")
        @PositiveOrZero(message = "{resource.fetch.children_limit.non_negative}")
        @Max(
            value = QueryRepository.MAX_LIMIT,
            message = " {resource.fetch.children_limit.too_big}")
        @DefaultValue(DEFAULT_CHILDREN_LIMIT_STRING)
        Integer childrenLimit) {

  private static final String DEFAULT_LABELS_LIMIT_STRING = "5";
  private static final String DEFAULT_ANCESTORS_LIMIT_STRING = "5";
  private static final String DEFAULT_CHILDREN_LIMIT_STRING = "10";
  private static final int DEFAULT_LABELS_LIMIT;
  private static final int DEFAULT_ANCESTORS_LIMIT;
  private static final int DEFAULT_CHILDREN_LIMIT;

  static {
    DEFAULT_LABELS_LIMIT =
        Validate.that(Integer.parseInt(DEFAULT_LABELS_LIMIT_STRING), "DEFAULT_LABELS_LIMIT")
            .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
            .get();
    DEFAULT_ANCESTORS_LIMIT =
        Validate.that(Integer.parseInt(DEFAULT_ANCESTORS_LIMIT_STRING), "DEFAULT_ANCESTORS_LIMIT")
            .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
            .get();
    DEFAULT_CHILDREN_LIMIT =
        Validate.that(Integer.parseInt(DEFAULT_CHILDREN_LIMIT_STRING), "DEFAULT_CHILDREN_LIMIT")
            .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
            .get();
  }

  public static @Nonnull ResourceFetchOptionsDto ofDefault() {
    return new ResourceFetchOptionsDto(
        emptySet(),
        emptyList(),
        DEFAULT_LABELS_LIMIT,
        DEFAULT_ANCESTORS_LIMIT,
        emptyList(),
        DEFAULT_CHILDREN_LIMIT);
  }
}
