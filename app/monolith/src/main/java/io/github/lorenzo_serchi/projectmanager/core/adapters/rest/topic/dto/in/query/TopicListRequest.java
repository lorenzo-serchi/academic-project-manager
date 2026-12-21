/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicUrgencyDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TopicListRequest(
    @QueryParam("text_search_query")
        @Parameter(
            description =
                "Text search query used to filter, rank, and order results by. Takes precedence on"
                    + " any other sort rule. The returned answer summary is a headline with"
                    + " relevant text highlighted. The headline is made up of at most '"
                    + TopicListOptionsDto.MAX_FRAGMENTS_KEY
                    + "' fragments, each with ["
                    + TopicListOptionsDto.MIN_WORDS_KEY
                    + ", "
                    + TopicListOptionsDto.MAX_WORDS_KEY
                    + "] words.")
        @Nullable
        String textSearchQuery,
    @QueryParam("assignment_id_in")
        @Parameter(
            description =
                "The identifier of the assignment of each topic must be amongst the given ones.")
        Set<String> assignmentIdIn,
    @QueryParam("urgency_gte")
        @Parameter(description = "The urgency must be greater (or equal) the given one.")
        @Nullable
        TopicUrgencyDto urgencyGreaterThanOrEqual,
    @QueryParam("urgency_lt")
        @Parameter(description = "The urgency must be less than the given one.")
        @Nullable
        TopicUrgencyDto urgencyLessThan,
    @QueryParam("active_before")
        @Parameter(
            description = "Date (exclusive) before which the topics must have last been active.")
        @Nullable
        Instant activeBefore,
    @QueryParam("active_after")
        @Parameter(
            description = "Date (inclusive) after which the topics must have last been active.")
        @Nullable
        Instant activeAfterOrAt,
    @QueryParam("created_before")
        @Parameter(description = "Date (exclusive) before which the topics must have been created.")
        @Nullable
        Instant createdBefore,
    @QueryParam("created_after")
        @Parameter(description = "Date (inclusive) after which the topics must have been created.")
        @Nullable
        Instant createdAfterOrAt,
    @QueryParam("label_id_in")
        @Parameter(
            description =
                "Identifiers of labels that topics must be assigned with. Note that, since labels"
                    + " are hierarchical, specifying a label will also include topics that are"
                    + " assigned with any descendant of that label.")
        Set<String> labelIds,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the topics. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<TopicSortRuleDto> sortRules,
    @Valid @BeanParam TopicListOptionsDto listOptions,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
