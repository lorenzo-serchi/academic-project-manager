/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.label.dto;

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

@Schema(name = "LabelsQuery", description = "Query to list labels.")
public record ListLabelsRequest(

    @QueryParam("id_in")
    @Parameter(description = "Identifiers of the labels to include.")
    @Nonnull Set<String> labelIds,

    @QueryParam("space_id")
    @Parameter(description = "Identifier of the space that the FAQs must belong to.")
    @Nullable String spaceId,

    @QueryParam("name_contains")
    @Parameter(
        description =
            "Name of the labels must contain the given substring. Filtering is case-insensitive.")
    @Nullable String nameContains,

    @QueryParam("has_parent")
    @Parameter(description = "Labels must be root-level labels with no parent.")
    @Nullable Boolean hasParent,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<LabelSortRuleDto> sortRules,

    @QueryParam("include")
    @Parameter(
        description =
            "Set of optional fields to include in the result. By default not included.")
    @Nonnull Set<LabelFieldDto> fieldInclusions,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
