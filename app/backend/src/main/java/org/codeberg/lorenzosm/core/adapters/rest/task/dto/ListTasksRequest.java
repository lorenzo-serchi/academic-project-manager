/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "TasksQuery", description = "Query to list tasks.")
public record ListTasksRequest(

    @QueryParam("text_search_query")
    @Parameter(
        description =
            "Text search query used to filter, rank, and order results by. Takes precedence on any other sort rule.")
    @Nullable String textSearchQuery,

    @QueryParam("space_id_in")
    @Parameter(description = "Identifiers of the spaces that the tasks must belong to.")
    @Nonnull Set<String> spaceIds,

    @QueryParam("title_contains")
    @Parameter(
        description = "Title of the tasks must contain the given substring (case-insensitive).")
    @Nullable String titleContains,

    @QueryParam("drafted")
    @Parameter(description = "Determines if the tasks must be drafted.")
    @Nullable Boolean drafted,

    @QueryParam("assigned")
    @Parameter(description = "Determines if the tasks must be assigned.")
    @Nullable Boolean assigned,

    @QueryParam("archived")
    @Parameter(description = "Determines if the tasks' assignment must be archived.")
    @Nullable Boolean archived,

    @QueryParam("published")
    @Parameter(description = "Determines if the tasks' assignment must be published.")
    @Nullable Boolean published,

    @QueryParam("label_id_in")
    @Parameter(
        description =
            "List of label identifiers that labels assigned to the task must have their identifier be included in.")
    @Nonnull Set<String> labelIds,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<TaskSortRuleDto> sortRules,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
