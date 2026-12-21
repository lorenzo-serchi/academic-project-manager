/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.out;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

// FIXME [readability] unfortunate alignment ('request') of Domain concept with Architecture
public record RequestResponse(
    @Schema(description = "The request representation.", required = true) @NotNull @Valid
        RequestDto request,
    @Schema(
            description = "Actions the current user is able to perform on the request.",
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        @Valid
        RequestCapabilitiesDto capabilities) {}
