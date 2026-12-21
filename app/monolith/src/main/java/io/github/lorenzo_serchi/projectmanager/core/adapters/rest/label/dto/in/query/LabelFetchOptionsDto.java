/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query;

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
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record LabelFetchOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the label. By default, none are included.")
        Set<LabelFetchOptionalFieldDto> fieldsToInclude,
    @QueryParam("ancestors_limit")
        @Parameter(description = "Limit to the number of ancestors included.")
        @DefaultValue(DEFAULT_ANCESTORS_LIMIT_STRING)
        @PositiveOrZero(message = "{label.fetch.ancestors_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {label.fetch.ancestors_limit.too_big}")
        Integer ancestorsLimit,
    @QueryParam("sort_children")
        @Parameter(
            description =
                "Sorting rules to apply to the children of the label. Latest value is chosen for a"
                    + " sort field, if multiple exist. Order of application is also determined by"
                    + " the latest occurrence.")
        List<@Valid LabelSortRuleDto> childrenSortRules,
    @QueryParam("children_limit")
        @Parameter(description = "Limit to the number of children included.")
        @DefaultValue(DEFAULT_CHILDREN_LIMIT_STRING)
        @PositiveOrZero(message = "{resource.fetch.children_limit.non_negative}")
        @Max(
            value = QueryRepository.MAX_LIMIT,
            message = " {resource.fetch.children_limit.too_big}")
        Integer childrenLimit) {

  private static final String DEFAULT_ANCESTORS_LIMIT_STRING = "5";
  private static final String DEFAULT_CHILDREN_LIMIT_STRING = "10";
  private static final int DEFAULT_ANCESTORS_LIMIT =
      Integer.parseInt(DEFAULT_ANCESTORS_LIMIT_STRING);
  private static final int DEFAULT_CHILDREN_LIMIT = Integer.parseInt(DEFAULT_CHILDREN_LIMIT_STRING);

  static {
    Validate.that(DEFAULT_ANCESTORS_LIMIT, "DEFAULT_ANCESTORS_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT);
    Validate.that(DEFAULT_CHILDREN_LIMIT, "DEFAULT_CHILDREN_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT);
  }

  public static @Nonnull LabelFetchOptionsDto ofDefault() {
    return new LabelFetchOptionsDto(
        emptySet(), DEFAULT_ANCESTORS_LIMIT, emptyList(), DEFAULT_CHILDREN_LIMIT);
  }
}
