/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.request.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "RequestCapabilities",
    description = "Actions a user is able to perform on a given request.",
    readOnly = true)
public record RequestCapabilitiesDto(
    @Schema(description = "Whether the user can accept the request.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canAccept,
    @Schema(description = "Whether the user can deny the request.", readOnly = true) @Valid @NotNull
        CapabilityDto canDeny) {}
