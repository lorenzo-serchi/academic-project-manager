/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelSortRuleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TaskListOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each task. By default, none are included.")
        Set<TaskListOptionalFieldDto> fieldsToInclude,
    @QueryParam("sort_labels")
        @Parameter(
            description =
                "Sorting rules to apply to the labels of the task (if included). Latest value is"
                    + " chosen for a sort field, if multiple exist. Order of application is also"
                    + " determined by the latest occurrence.")
        List<LabelSortRuleDto> labelsSortRules,
    @QueryParam("labels_limit")
        @Parameter(description = "Limit to the number of labels included.")
        @PositiveOrZero(message = "{task.list.labels_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {task.list.labels_limit.too_big}")
        @DefaultValue(DEFAULT_LABELS_LIMIT_STRING)
        Integer labelsLimit,
    @QueryParam("statement_summary_cutoff")
        @PositiveOrZero(message = "{task.list.statement_summary_cutoff.negative}")
        @Parameter(
            description =
                "Number of characters to include in the statement summary when no text search"
                    + " query is applied. If unspecified, the whole statement is included.")
        @Nullable
        Integer statementSummaryCutoff,
    @QueryParam(MAX_FRAGMENTS_KEY)
        @DefaultValue(DEFAULT_MAX_FRAGMENTS_STRING)
        @PositiveOrZero(message = "{task.list.statement_headline_max_fragments.negative}")
        @Parameter(
            description =
                "Maximum number of fragments that will be included in the statement headline. If"
                    + " set to 0, a non-fragment based headline generation method."
                    + " Applies when a text search query is performed.")
        Integer statementHeadlineMaxFragments,
    @QueryParam(MIN_WORDS_KEY)
        @DefaultValue(DEFAULT_MIN_WORDS_STRING)
        @Positive(message = "{task.list.statement_headline_min_words.negative_or_0}")
        @Parameter(
            description =
                "Minimum number of words that will be included in each fragment of the statement"
                    + " headline. Applies when a text search query is performed.")
        Integer statementHeadlineMinWords,
    @QueryParam(MAX_WORDS_KEY)
        @DefaultValue(DEFAULT_MAX_WORDS_STRING)
        @Positive(message = "{task.list.statement_headline_max_words.negative_or_0}")
        @Parameter(
            description =
                "Maximum number of words that will be included in each fragment of the statement"
                    + " headline. Applies when a text search query is performed.")
        Integer statementHeadlineMaxWords) {

  static final String MAX_FRAGMENTS_KEY = "statement_headline_max_fragments";
  static final String MIN_WORDS_KEY = "statement_headline_min_words";
  static final String MAX_WORDS_KEY = "statement_headline_max_words";
  private static final String DEFAULT_LABELS_LIMIT_STRING = "10";
  private static final String DEFAULT_MAX_FRAGMENTS_STRING = "5";
  private static final String DEFAULT_MIN_WORDS_STRING = "1";
  private static final String DEFAULT_MAX_WORDS_STRING = "50";

  // FIXME [api] is there a better approach? this shows the violation as a field violation
  @AssertTrue(message = "{task.list.min_words_must_be_less_than_max_words}")
  public boolean isMinWordsLessThanMaxWords() {
    return statementHeadlineMinWords < statementHeadlineMaxWords;
  }
}
