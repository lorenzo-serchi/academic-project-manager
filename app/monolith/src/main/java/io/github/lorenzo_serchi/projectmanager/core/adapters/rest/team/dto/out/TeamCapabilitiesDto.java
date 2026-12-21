/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.out;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TeamCapabilities",
    description = "Actions a user is able to perform on a given team.",
    readOnly = true)
public record TeamCapabilitiesDto(
    @Schema(description = "Whether the user can request to join the team.", readOnly = true)
        @NotNull
        CapabilityDto canJoin,
    @Schema(description = "Whether the user can leave the team.", readOnly = true) @NotNull
        CapabilityDto canLeave,
    @Schema(description = "Whether the user can make the team discoverable.", readOnly = true)
        @NotNull
        CapabilityDto canShow,
    @Schema(description = "Whether the user can hide the team.", readOnly = true) @NotNull
        CapabilityDto canHide,
    @Schema(description = "Whether the user can verify the team.", readOnly = true) @NotNull
        CapabilityDto canVerify,
    @Schema(description = "Whether the user can request verification of the team.", readOnly = true)
        @NotNull
        CapabilityDto canRequestVerification,
    @Schema(description = "Whether the the team is assignable.", readOnly = true) @NotNull
        CapabilityDto canAssign,
    @Schema(description = "Whether the user can delete the team.", readOnly = true) @NotNull
        CapabilityDto canDelete) {}
