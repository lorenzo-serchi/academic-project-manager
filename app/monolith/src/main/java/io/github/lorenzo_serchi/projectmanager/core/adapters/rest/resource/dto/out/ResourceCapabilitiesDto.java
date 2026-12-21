/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourceCapabilities",
    description = "Actions a user is able to perform on a given resource.",
    readOnly = true)
public record ResourceCapabilitiesDto(
    @Schema(description = "Whether the user can comment on the resource.", readOnly = true)
        @NotNull
        @Valid
        CapabilityDto canComment,
    @Schema(description = "Whether the user can add children to the resource.", readOnly = true)
        @NotNull
        @Valid
        CapabilityDto canAddChildren,
    @Schema(description = "Whether the user can move the resource.", readOnly = true)
        @NotNull
        @Valid
        CapabilityDto canMove,
    @Schema(description = "Whether the user can archive the resource.", readOnly = true)
        @NotNull
        @Valid
        CapabilityDto canArchive,
    @Schema(description = "Whether the user can delete the resource.", readOnly = true)
        @NotNull
        @Valid
        CapabilityDto canDelete,
    @Schema(description = "Whether the user can rename the resource.", readOnly = true)
        @NotNull
        @Valid
        CapabilityDto canRename,
    @Schema(description = "Whether the user can add labels to the resource.", readOnly = true)
        @NotNull
        @Valid
        CapabilityDto canAddLabels,
    @Schema(description = "Whether the user can remove labels from the resource.", readOnly = true)
        @NotNull
        @Valid
        CapabilityDto canRemoveLabels) {}
