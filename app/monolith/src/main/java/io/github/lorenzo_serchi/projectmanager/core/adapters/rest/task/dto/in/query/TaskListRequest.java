/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TaskListRequest(
    @QueryParam("text_search_query")
        @Parameter(
            description =
                "Text search query used to filter, rank, and order results by. Takes precedence on"
                    + " any other sort rule. The returned statement summary is a headline with"
                    + " relevant text highlighted. The headline is made up of at most '"
                    + TaskListOptionsDto.MAX_FRAGMENTS_KEY
                    + "' fragments, each with ["
                    + TaskListOptionsDto.MIN_WORDS_KEY
                    + ", "
                    + TaskListOptionsDto.MAX_WORDS_KEY
                    + "] words.")
        @Nullable
        String textSearchQuery,
    @QueryParam("pending_request")
        @Parameter(
            description =
                "Whether the tasks must have a pending assignment request made by a team.")
        @Nullable
        Boolean pendingRequest,
    @QueryParam("space_id_in")
        @Parameter(description = "Identifiers of the spaces that the tasks must belong to.")
        Set<String> spaceIds,
    @QueryParam("creator_user_id")
        @Parameter(
            description =
                "Identifier of the user that the task must have been created by. If the user does not "
                    + "exist, this filter does not apply.")
        @Nullable
        String creatorUserId,
    @QueryParam("title_contains")
        @Parameter(
            description = "Title of the tasks must contain the given substring (case-insensitive).")
        @Nullable
        String titleContains,
    @QueryParam("drafted")
        @Parameter(description = "Determines if the tasks must be drafted.")
        @Nullable
        Boolean drafted,
    @QueryParam("assigned")
        @Parameter(description = "Determines if the tasks must be assigned.")
        @Nullable
        Boolean assigned,
    @QueryParam("archived")
        @Parameter(description = "Determines if the tasks' assignment must be archived.")
        @Nullable
        Boolean archived,
    @QueryParam("published")
        @Parameter(description = "Determines if the tasks' assignment must be published.")
        @Nullable
        Boolean published,
    @QueryParam("label_id_in")
        @Parameter(
            description =
                "Identifiers of labels that tasks must be assigned with. Note that, since labels"
                    + " are hierarchical, specifying a label will also include tasks that are"
                    + " assigned with any descendant of that label.")
        Set<String> labelIds,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the tasks. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<@Valid TaskSortRuleDto> sortRules,
    @Valid @BeanParam TaskListOptionsDto listOptions,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
