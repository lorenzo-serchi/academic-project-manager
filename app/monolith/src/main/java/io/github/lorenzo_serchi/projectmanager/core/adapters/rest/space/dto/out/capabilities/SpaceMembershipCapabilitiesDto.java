/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.capabilities;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceMembershipCapabilities",
    description = "Actions a user is able to perform on a given space with respect to membership.",
    readOnly = true)
public record SpaceMembershipCapabilitiesDto(
    @Schema(description = "Whether the user can join the space.", readOnly = true) @NotNull @Valid
        CapabilityDto canJoin,
    @Schema(description = "Whether the user can rejoin the space.", readOnly = true) @NotNull @Valid
        CapabilityDto canRejoin,
    @Schema(description = "Whether the user can leave the space.", readOnly = true) @NotNull @Valid
        CapabilityDto canLeave) {}
