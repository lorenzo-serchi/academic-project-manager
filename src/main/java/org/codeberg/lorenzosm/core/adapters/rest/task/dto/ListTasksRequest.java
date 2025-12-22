/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(description = "Request to list tasks.")
public record ListTasksRequest(

    @QueryParam("title_contains")
    @Parameter(description = "Title of the tasks must contain the given substring. Filtering is case-insensitive.")
    @Nullable String titleContains,

    @QueryParam("drafted")
    @Parameter(description = "Determines if the tasks must be drafted.")
    @Nullable Boolean drafted,

    @QueryParam("assigned")
    @Parameter(description = "Determines if the tasks must be assigned.")
    @Nullable Boolean assigned,

    @QueryParam("archived")
    @Parameter(description = "Determines if the tasks must be archived.")
    @Nullable Boolean archived,

    @QueryParam("published")
    @Parameter(description = "Determines if the tasks must be published.")
    @Nullable Boolean published,

    @QueryParam("label_id_in")
    @Parameter(description = "List of label identifiers that labels assigned to the task must have their identifier be included in.")
    @Nonnull Set<String> labelIds,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
