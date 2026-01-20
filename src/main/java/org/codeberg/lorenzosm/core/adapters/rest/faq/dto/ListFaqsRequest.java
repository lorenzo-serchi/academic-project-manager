/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.LabelSortRuleDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "FaqsQuery", description = "Query to list FAQs.")
public record ListFaqsRequest(

    @QueryParam("space_id")
    @Parameter(description = "Identifier of the space that the FAQs must belong to.")
    @Nullable String spaceId,

    @QueryParam("drafted")
    @Parameter(description = "Determines if the FAQ must be drafted.")
    @Nullable Boolean drafted,

    @QueryParam("sort")
    @Parameter(description = "Sorting rules to apply to the data. Latest value is chosen for a "
        + "sort field, if multiple exist. Order of application is also determined by the latest "
        + "occurrence.")
    @Nonnull List<LabelSortRuleDto> sortRules,

    @BeanParam
    @Valid
    @Nonnull PaginationRequest paginationRequest) {}
