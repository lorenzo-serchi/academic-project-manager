/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.out;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record SpaceMemberResponse(
    @Schema(description = "The space member representation.", required = true) @NotNull @Valid
        SpaceMemberDto spaceMember,
    @Schema(
            description = "Actions the current user is able to perform on the space member.",
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        @Valid
        SpaceMemberCapabilitiesDto capabilities) {}
