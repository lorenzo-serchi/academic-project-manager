/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query;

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
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageSortRuleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TopicFetchOptionsDto(
    @QueryParam("sort_root_messages")
        @Parameter(
            description =
                "Sorting rules to apply to the root messages of the topic (if included). Latest"
                    + " value is chosen for a sort field, if multiple exist. Order of application"
                    + " is also determined by the latest occurrence.")
        List<TopicMessageSortRuleDto> rootMessagesSortRules,
    @QueryParam("root_messages_limit")
        @Parameter(description = "Limit to the number of root messages included.")
        @DefaultValue(DEFAULT_ROOT_MESSAGES_LIMIT_STRING)
        @PositiveOrZero(message = "{topic.fetch.root_messages_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {topic.fetch.messages_limit.too_big}")
        Integer rootMessagesLimit,
    @QueryParam("sort_labels")
        @Parameter(
            description =
                "Sorting rules to apply to the labels assigned to the topic. Latest value is chosen"
                    + " for a sort field, if multiple exist. Order of application is also determined"
                    + " by the latest occurrence.")
        List<@Valid LabelSortRuleDto> labelsSortRules,
    @QueryParam("labels_limit")
        @Parameter(description = "Limit to the number of topic labels included.")
        @DefaultValue(DEFAULT_LABELS_LIMIT_STRING)
        @PositiveOrZero(message = "{topic.fetch.labels_limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = " {topic.fetch.labels_limit.too_big}")
        Integer labelsLimit,
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in the topic. By default, none are included.")
        Set<TopicFetchOptionalFieldDto> fieldsToInclude) {

  static final String DEFAULT_ROOT_MESSAGES_LIMIT_STRING = "50";
  static final String DEFAULT_LABELS_LIMIT_STRING = "20";
  static final int DEFAULT_ROOT_MESSAGES_LIMIT;
  static final int DEFAULT_LABELS_LIMIT;

  static {
    DEFAULT_ROOT_MESSAGES_LIMIT =
        Validate.that(
                Integer.parseInt(DEFAULT_ROOT_MESSAGES_LIMIT_STRING), "DEFAULT_ROOT_MESSAGES_LIMIT")
            .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
            .get();
    DEFAULT_LABELS_LIMIT =
        Validate.that(Integer.parseInt(DEFAULT_LABELS_LIMIT_STRING), "DEFAULT_LABELS_LIMIT")
            .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
            .get();
  }

  public static @Nonnull TopicFetchOptionsDto ofDefault() {
    return new TopicFetchOptionsDto(
        emptyList(), DEFAULT_ROOT_MESSAGES_LIMIT, emptyList(), DEFAULT_LABELS_LIMIT, emptySet());
  }
}
