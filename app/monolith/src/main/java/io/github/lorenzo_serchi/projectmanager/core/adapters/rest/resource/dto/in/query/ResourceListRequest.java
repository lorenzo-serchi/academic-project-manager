/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query;

import jakarta.activation.MimeType;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record ResourceListRequest(
    @QueryParam("text_search_query")
        @Parameter(
            description =
                "Text search query used to filter, rank, and order results by. Takes precedence on any other sort rule.")
        @Nullable
        String textSearchQuery,
    @QueryParam("id_in") @Parameter(description = "Identifiers of the resources to include.")
        Set<String> resourceIds,
    @QueryParam("assignment_in")
        @Parameter(description = "Identifiers of assignments the resources must belong to.")
        Set<String> assignmentIds,
    @QueryParam("media_type")
        @Parameter(description = "Media type of the resource (according to RFC 6338).")
        @Nullable
        MimeType mediaType,
    @QueryParam("name_contains")
        @Parameter(
            description =
                "Name of the resource must contain the given substring. Filtering is case-insensitive.")
        @Nullable
        String nameContains,
    @QueryParam("name")
        @Parameter(
            description =
                "Name of the resource must equal the given substring. Filtering is case-sensitive.")
        @Nullable
        String name,
    @QueryParam("path")
        @Parameter(description = "The resources must be a direct child of the given path.")
        @Nullable
        String path,
    @QueryParam("full_path")
        @Parameter(description = "The resource's full path must match the given one.")
        @Nullable
        String fullPath,
    @QueryParam("parent_folder_id")
        @Parameter(description = "The parent folder must have the given identifier.")
        @Nullable
        String parentFolderId,
    @QueryParam("root_only")
        @Parameter(
            description = "Only root-level resources (i.e., those with no parents) are included.")
        @Nullable
        Boolean rootOnly,
    @QueryParam("published")
        @Parameter(description = "The resource must belong to a published assignment.")
        @Nullable
        Boolean published,
    @QueryParam("created_after")
        @Parameter(
            description = "Date (inclusive) after which the resource must have been created.")
        @Nullable
        Instant createdAfterOrAt,
    @QueryParam("created_before")
        @Parameter(
            description = "Date (exclusive) before which the resource must have been created.")
        @Nullable
        Instant createdBefore,
    @QueryParam("creator_user_id")
        @Parameter(description = "User identifier that the creator of the resource must have.")
        @Nullable
        String creatorUserId,
    @QueryParam("score_gte")
        @Parameter(
            description =
                "The value of the score given to the assignment the resource belongs to must be greater "
                    + "(or equal) than the given one.")
        @Nullable
        BigDecimal scoreGreaterThanOrEqual,
    @QueryParam("score_lt")
        @Parameter(
            description =
                "The value of the score given to the assignment the resource belongs to must be (strictly) "
                    + "less than than the given one.")
        @Nullable
        BigDecimal scoreLessThan,
    @QueryParam("label_in")
        @Parameter(
            description =
                "Identifiers of labels that resources must be assigned with. Note that, since labels"
                    + " are hierarchical, specifying a label will also include resources that are"
                    + " assigned with any descendant of that label.")
        Set<String> labelIds,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the resources. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<@Valid ResourceSortRuleDto> sortRules,
    @Valid @BeanParam ResourceListOptionsDto listOptions,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
