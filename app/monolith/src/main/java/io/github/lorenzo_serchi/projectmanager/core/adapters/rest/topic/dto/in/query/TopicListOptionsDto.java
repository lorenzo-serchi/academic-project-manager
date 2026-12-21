/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query;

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
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageSortRuleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TopicListOptionsDto(
    @QueryParam("sort_root_messages")
        @Parameter(
            description =
                "Sorting rules to apply to the root messages of the topic (if included). Latest"
                    + " value is chosen for a sort field, if multiple exist. Order of application"
                    + " is also determined by the latest occurrence.")
        List<TopicMessageSortRuleDto> rootMessagesSortRules,
    @QueryParam("root_messages_limit")
        @Parameter(description = "Limit to the number of root messages included.")
        @PositiveOrZero(message = "{topic.list.root_messages_limit.non_negative}")
        @Max(
            value = QueryRepository.MAX_LIMIT,
            message = " {topic.list.root_messages_limit.too_big}")
        @DefaultValue(DEFAULT_ROOT_MESSAGES_LIMIT_STRING)
        Integer rootMessagesLimit,
    @QueryParam("sort_labels")
        @Parameter(
            description =
                "Sorting rules to apply to the labels of the topic (if included). Latest value is"
                    + " chosen for a sort field, if multiple exist. Order of application is also"
                    + " determined by the latest occurrence.")
        List<LabelSortRuleDto> labelsSortRules,
    @QueryParam("labels_limit")
        @Parameter(description = "Limit to the number of labels included.")
        @PositiveOrZero(message = "{topic.list.labels_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {topic.list.labels_limit.too_big}")
        @DefaultValue(DEFAULT_LABELS_LIMIT_STRING)
        Integer labelsLimit,
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each topic. By default, none are included.")
        Set<TopicListOptionalFieldDto> fieldsToInclude,
    @QueryParam("body_summary_cutoff")
        @PositiveOrZero(message = "{topic.list.body_summary_cutoff.negative}")
        @Parameter(
            description =
                "Number of characters to include in the body summary when no text search"
                    + " query is applied. If unspecified, the whole body is included.")
        @Nullable
        Integer bodySummaryCutoff,
    @QueryParam(MAX_FRAGMENTS_KEY)
        @DefaultValue(DEFAULT_MAX_FRAGMENTS_STRING)
        @PositiveOrZero(message = "{topic.list.body_headline_max_fragments.negative}")
        @Parameter(
            description =
                "Maximum number of fragments that will be included in the body headline. If"
                    + " set to 0, a non-fragment based headline generation method."
                    + " Applies when a text search query is performed.")
        Integer bodyHeadlineMaxFragments,
    @QueryParam(MIN_WORDS_KEY)
        @DefaultValue(DEFAULT_MIN_WORDS_STRING)
        @Positive(message = "{topic.list.body_headline_min_words.negative_or_0}")
        @Parameter(
            description =
                "Minimum number of words that will be included in each fragment of the body"
                    + " headline. Applies when a text search query is performed.")
        Integer bodyHeadlineMinWords,
    @QueryParam(MAX_WORDS_KEY)
        @DefaultValue(DEFAULT_MAX_WORDS_STRING)
        @Positive(message = "{topic.list.body_headline_max_words.negative_or_0}")
        @Parameter(
            description =
                "Maximum number of words that will be included in each fragment of the body"
                    + " headline. Applies when a text search query is performed.")
        Integer bodyHeadlineMaxWords) {

  static final String MAX_FRAGMENTS_KEY = "body_headline_max_fragments";
  static final String MIN_WORDS_KEY = "body_headline_min_words";
  static final String MAX_WORDS_KEY = "body_headline_max_words";
  private static final String DEFAULT_LABELS_LIMIT_STRING = "10";
  private static final String DEFAULT_ROOT_MESSAGES_LIMIT_STRING = "10";
  private static final String DEFAULT_MAX_FRAGMENTS_STRING = "5";
  private static final String DEFAULT_MIN_WORDS_STRING = "1";
  private static final String DEFAULT_MAX_WORDS_STRING = "50";

  static {
    Validate.that(Integer.parseInt(DEFAULT_LABELS_LIMIT_STRING), "DEFAULT_LABELS_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
    Validate.that(
            Integer.parseInt(DEFAULT_ROOT_MESSAGES_LIMIT_STRING), "DEFAULT_ROOT_MESSAGES_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
  }

  // FIXME [api] is there a better approach? this shows the violation as a field violation
  @AssertTrue(message = "{topic.list.min_words_must_be_less_than_max_words}")
  public boolean isMinWordsLessThanMaxWords() {
    return bodyHeadlineMinWords < bodyHeadlineMaxWords;
  }
}
