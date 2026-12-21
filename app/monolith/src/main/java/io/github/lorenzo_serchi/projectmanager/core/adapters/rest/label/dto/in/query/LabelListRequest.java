/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record LabelListRequest(
    @QueryParam("id_in") @Parameter(description = "Identifiers of the labels to include.")
        Set<String> labelIds,
    @QueryParam("id_not_in") @Parameter(description = "Identifiers of the labels to not include.")
        Set<String> excludedLabelIds,
    @QueryParam("space_id")
        @Parameter(description = "Identifier of the space that the FAQs must belong to.")
        @Nullable
        String spaceId,
    @QueryParam("name_contains")
        @Parameter(
            description =
                "Name of the labels must contain the given substring. Filtering is case-insensitive.")
        @Nullable
        String nameContains,
    @QueryParam("name")
        @Parameter(
            description =
                "Name of the labels must be equal to the given substring. Filtering is case-insensitive.")
        @Nullable
        String name,
    @QueryParam("has_parent")
        @Parameter(description = "Whether the labels must have a parent or not.")
        @Nullable
        Boolean hasParent,
    @QueryParam("parent_label_id")
        @Parameter(description = "Labels must have the provided label as a parent.")
        @Nullable
        String parentLabelId,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the labels. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<@Valid LabelSortRuleDto> sortRules,
    @Valid @BeanParam LabelListOptionsDto listOptions,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
