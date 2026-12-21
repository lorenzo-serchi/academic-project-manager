/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourceaction.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.out.ResourceActionTypeDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record ResourceActionListRequest(
    @QueryParam("type_in")
        @Parameter(description = "The type of the action must be included in the given ones.")
        Set<ResourceActionTypeDto> typeIn,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the resource actions. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<@Valid ResourceActionSortRuleDto> sortRules,
    @QueryParam("occurred_after")
        @Parameter(description = "Date (inclusive) after which the action must have occurred.")
        @Nullable
        Instant occurredAfterOrAt,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
