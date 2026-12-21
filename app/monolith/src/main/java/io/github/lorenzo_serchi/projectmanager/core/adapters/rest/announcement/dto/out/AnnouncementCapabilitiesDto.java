/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.out;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AnnouncementCapabilities",
    description = "Actions a user is able to perform on a given announcement.",
    readOnly = true)
public record AnnouncementCapabilitiesDto(
    @Schema(description = "Whether the user can change the title.", readOnly = true) @NotNull
        CapabilityDto canChangeTitle,
    @Schema(description = "Whether the user can change the message.", readOnly = true) @NotNull
        CapabilityDto canChangeMessage,
    @Schema(description = "Whether the user can delete the message.", readOnly = true) @NotNull
        CapabilityDto canDelete) {}
