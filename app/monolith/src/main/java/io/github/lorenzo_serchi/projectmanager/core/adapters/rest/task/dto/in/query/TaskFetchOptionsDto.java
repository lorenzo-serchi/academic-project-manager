/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query;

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

public record TaskFetchOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the task. By default, none are included.")
        Set<TaskFetchOptionalFieldDto> fieldsToInclude,
    @QueryParam("sort_labels")
        @Parameter(
            description =
                "Sorting rules to apply to the labels assigned to the task. Latest value is chosen"
                    + " for a sort field, if multiple exist. Order of application is also"
                    + " determined by the latest occurrence.")
        List<@Valid LabelSortRuleDto> labelsSortRules,
    @QueryParam("labels_limit")
        @Parameter(description = "Limit to the number of labels included.")
        @DefaultValue(DEFAULT_LABELS_LIMIT_STRING)
        @PositiveOrZero(message = "{task.fetch.labels_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = "{task.fetch.labels_limit.too_big}")
        Integer labelsLimit) {

  private static final String DEFAULT_LABELS_LIMIT_STRING = "5";
  private static final int DEFAULT_LABELS_LIMIT;

  static {
    DEFAULT_LABELS_LIMIT =
        Validate.that(Integer.parseInt(DEFAULT_LABELS_LIMIT_STRING), "DEFAULT_LABELS_LIMIT")
            .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
            .get();
  }

  public static @Nonnull TaskFetchOptionsDto ofDefault() {
    return new TaskFetchOptionsDto(emptySet(), emptyList(), DEFAULT_LABELS_LIMIT);
  }
}
