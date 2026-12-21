/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceMemberCapabilities",
    description = "Actions a user is able to perform on a given space member.",
    readOnly = true)
public record SpaceMemberCapabilitiesDto(
    @Schema(
            description = "Whether the user can change the about section of the space member.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeAbout,
    @Schema(
            description =
                "Whether the user can change the active advisories limit of the space member.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeActiveAdvisoriesLimit,
    @Schema(description = "Whether the user can advise an assignment.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canAdvise) {}
