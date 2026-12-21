/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query;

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
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelSortRuleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record FaqListOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each FAQ. By default, none are included.")
        Set<FaqListOptionalFieldDto> fieldsToInclude,
    @QueryParam("sort_labels")
        @Parameter(
            description =
                "Sorting rules to apply to the labels of the FAQ (if included). Latest value is"
                    + " chosen for a sort field, if multiple exist. Order of application is also"
                    + " determined by the latest occurrence.")
        List<LabelSortRuleDto> labelsSortRules,
    @QueryParam("labels_limit")
        @Parameter(description = "Limit to the number of labels included.")
        @PositiveOrZero(message = "{faq.list.labels_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {faq.list.labels_limit.too_big}")
        @DefaultValue(DEFAULT_LABELS_LIMIT_STRING)
        Integer labelsLimit,
    @QueryParam("answer_summary_cutoff")
        @Parameter(
            description =
                "Number of characters to include in the answer summary when no text search"
                    + " query is applied. If unspecified, the whole answer is included.")
        @PositiveOrZero(message = "{faq.list.answer_summary_cutoff.negative}")
        @Nullable
        Integer answerSummaryCutoff,
    @QueryParam(MAX_FRAGMENTS_KEY)
        @Parameter(
            description =
                "Maximum number of fragments that will be included in the answer headline. If"
                    + " set to 0, a non-fragment based headline generation method."
                    + " Applies when a text search query is performed.")
        @DefaultValue(DEFAULT_MAX_FRAGMENTS_STRING)
        @PositiveOrZero(message = "{faq.list.answer_headline_max_fragments.negative}")
        Integer answerHeadlineMaxFragments,
    @QueryParam(MIN_WORDS_KEY)
        @Parameter(
            description =
                "Minimum number of words that will be included in each fragment of the answer"
                    + " headline. Applies when a text search query is performed.")
        @DefaultValue(DEFAULT_MIN_WORDS_STRING)
        @Positive(message = "{faq.list.answer_headline_min_words.negative_or_0}")
        Integer answerHeadlineMinWords,
    @QueryParam(MAX_WORDS_KEY)
        @Parameter(
            description =
                "Maximum number of words that will be included in each fragment of the answer"
                    + " headline. Applies when a text search query is performed.")
        @DefaultValue(DEFAULT_MAX_WORDS_STRING)
        @Positive(message = "{faq.list.answer_headline_max_words.negative_or_0}")
        Integer answerHeadlineMaxWords) {

  static final String MAX_FRAGMENTS_KEY = "answer_headline_max_fragments";
  static final String MIN_WORDS_KEY = "answer_headline_min_words";
  static final String MAX_WORDS_KEY = "answer_headline_max_words";
  private static final String DEFAULT_LABELS_LIMIT_STRING = "10";
  private static final String DEFAULT_MAX_FRAGMENTS_STRING = "5";
  private static final String DEFAULT_MIN_WORDS_STRING = "1";
  private static final String DEFAULT_MAX_WORDS_STRING = "50";

  static {
    Validate.that(Integer.parseInt(DEFAULT_LABELS_LIMIT_STRING), "DEFAULT_LABELS_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
  }

  @AssertTrue(message = "{faq.list.min_words_must_be_less_than_max_words}")
  public boolean isMinWordsLessThanMaxWords() {
    return answerHeadlineMinWords < answerHeadlineMaxWords;
  }
}
