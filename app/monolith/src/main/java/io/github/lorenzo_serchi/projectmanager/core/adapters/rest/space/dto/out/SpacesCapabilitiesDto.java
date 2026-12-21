/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpacesCapabilities",
    description = "Actions a user is able to perform with respect to spaces.",
    readOnly = true)
public record SpacesCapabilitiesDto(
    @Schema(description = "Whether the user can create a space.", readOnly = true) @NotNull @Valid
        CapabilityDto canCreateSpace) {}
