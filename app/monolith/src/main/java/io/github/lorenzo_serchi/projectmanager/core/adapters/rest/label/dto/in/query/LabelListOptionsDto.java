/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record LabelListOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each label. By default, none are included.")
        Set<LabelListOptionalFieldDto> fieldsToInclude,
    @QueryParam("ancestors_limit")
        @Parameter(description = "Limit to the number of ancestors included.")
        @PositiveOrZero(message = "{label.list.ancestors_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {label.list.ancestors_limit.too_big}")
        @DefaultValue(DEFAULT_ANCESTORS_LIMIT_STRING)
        Integer ancestorsLimit,
    @QueryParam("children_limit")
        @Parameter(description = "Limit to the number of children included for each label.")
        @DefaultValue(DEFAULT_CHILDREN_LIMIT_STRING)
        @PositiveOrZero(message = "{label.list.children_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {label.list.children_limit.too_big}")
        Integer childrenLimit) {

  private static final String DEFAULT_ANCESTORS_LIMIT_STRING = "5";
  private static final String DEFAULT_CHILDREN_LIMIT_STRING = "10";

  static {
    Validate.that(Integer.parseInt(DEFAULT_ANCESTORS_LIMIT_STRING), "DEFAULT_ANCESTORS_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
    Validate.that(Integer.parseInt(DEFAULT_CHILDREN_LIMIT_STRING), "DEFAULT_CHILDREN_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
  }
}
