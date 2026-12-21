/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamMemberCapabilities",
    description = "Actions a user is able to perform on a given team member.",
    readOnly = true)
public record TeamMemberCapabilitiesDto(
    @Schema(
            description =
                "Whether the user can give publishing consent on behalf of the space member.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canGivePublishingConsent,
    @Schema(
            description = "Whether the user can withhold the space member's publishing consent.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canWithholdPublishingConsent) {}
