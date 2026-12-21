/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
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
