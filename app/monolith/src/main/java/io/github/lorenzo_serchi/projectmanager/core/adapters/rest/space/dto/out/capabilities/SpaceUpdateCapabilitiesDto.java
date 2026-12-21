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
    name = "SpaceUpdateCapabilities",
    description = "Actions a user is able to perform on a given space's fields.",
    readOnly = true)
public record SpaceUpdateCapabilitiesDto(
    @Schema(description = "Whether the user can change the candidate password of the space.")
        @NotNull
        @Valid
        CapabilityDto canChangeCandidatePassword,
    @Schema(description = "Whether the user can change the advisor password of the space.")
        @NotNull
        @Valid
        CapabilityDto canChangeAdvisorPassword,
    @Schema(description = "Whether the user can change the name of the space.") @NotNull @Valid
        CapabilityDto canChangeName,
    @Schema(description = "Whether the user can change the description of the space.")
        @NotNull
        @Valid
        CapabilityDto canChangeDescription,
    @Schema(description = "Whether the user can lock the space.") @NotNull @Valid
        CapabilityDto canLock,
    @Schema(description = "Whether the user can unlock the space.") @NotNull @Valid
        CapabilityDto canUnlock,
    @Schema(description = "Whether the user can make the space discoverable.") @NotNull @Valid
        CapabilityDto canShow,
    @Schema(description = "Whether the user can hide the space.") @NotNull @Valid
        CapabilityDto canHide,
    @Schema(description = "Whether the user can delete the space.") @NotNull @Valid
        CapabilityDto canDelete) {}
