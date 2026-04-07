/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource.dto;

import jakarta.activation.MimeType;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "ResourcesQuery", description = "Query to list resources.")
public record ListResourcesRequest(

    @QueryParam("assignment_in")
    @Parameter(description = "Identifiers of assignments the resources must belong to.")
    @Nonnull Set<String> assignmentIds,

    @QueryParam("media_type")
    @Parameter(description = "Media type of the resource (according to RFC 6338).")
    @Nullable MimeType mediaType,

    @QueryParam("name_contains")
    @Parameter(
        description =
            "Name of the resource must contain the given substring. Filtering is case-insensitive.")
    @Nullable String nameContains,

    @QueryParam("path")
    @Parameter(description = "The resources must be a direct child of the given path.")
    @Nullable String path,

    @QueryParam("parent_folder")
    @Parameter(description = "The parent folder must have the given identifier.")
    @Nullable String parentFolderId,

    @QueryParam("root_only")
    @Parameter(description = "Only root-level resources (i.e., those with no parents) are included.")
    @Nullable Boolean rootOnly,

    @QueryParam("published")
    @Parameter(description = "The resource must belong to a published assignment.")
    @Nullable Boolean published,

    @QueryParam("created_after")
    @Parameter(
        description = "Date (inclusive) after which the resource must have been created.")
    @Nullable Instant createdAfterOrAt,

    @QueryParam("created_before")
    @Parameter(
        description = "Date (exclusive) before which the resource must have been created.")
    @Nullable Instant createdBefore,

    @QueryParam("creator_user_id")
    @Parameter(description = "User identifier that the creator of the resource must have.")
    @Nullable String creatorUserId,

    @QueryParam("label_in")
    @Parameter(description = "Identifiers of the labels that the resource must have.")
    @Nonnull Set<String> labelIds,

    @QueryParam("score_gte")
    @Parameter(
        description =
            "The value of the score given to the assignment the resource belongs to must be greater "
                + "(or equal) than the given one.")
    @Nullable BigDecimal scoreGreaterThanOrEqual,

    @QueryParam("score_lt")
    @Parameter(
        description =
            "The value of the score given to the assignment the resource belongs to must be (strictly) "
                + "less than than the given one.")
    @Nullable BigDecimal scoreLessThan,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<ResourceSortRuleDto> sortRules,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
