/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "LabelCapabilities",
    description = "Actions a user is able to perform on a given label.",
    readOnly = true)
public record LabelCapabilitiesDto(
    @Schema(description = "Whether the user can modify the name of the label.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeName,
    @Schema(
            description = "Whether the user can modify the description of the label.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeDescription,
    @Schema(description = "Whether the user can modify the color of the label.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeColor,
    @Schema(description = "Whether the user can add children.", readOnly = true) @NotNull @Valid
        CapabilityDto canAddChildren,
    @Schema(description = "Whether the user can delete the label.", readOnly = true) @NotNull @Valid
        CapabilityDto canDelete) {}
