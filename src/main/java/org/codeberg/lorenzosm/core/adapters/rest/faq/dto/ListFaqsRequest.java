/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(description = "Request to list FAQs.")
public record ListFaqsRequest(

    @QueryParam("space_id")
    @Parameter(description = "Identifier of the space that the FAQs must belong to.")
    @Nullable String spaceId,

    @QueryParam("drafted")
    @Parameter(description = "Determines if the FAQ must be drafted.")
    @Nullable Boolean drafted,

    @BeanParam
    @Valid
    @Nonnull PaginationRequest paginationRequest) {}
