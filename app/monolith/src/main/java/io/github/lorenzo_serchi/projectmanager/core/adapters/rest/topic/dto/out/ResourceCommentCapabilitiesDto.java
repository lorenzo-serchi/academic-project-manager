/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourceCommentCapabilities",
    description = "Actions a user is able to perform on a given resource comment.",
    readOnly = true)
public record ResourceCommentCapabilitiesDto(
    @Schema(description = "Whether the user can change the text on the comment.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeText,
    @Schema(description = "Whether the user can delete the comment.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canDelete) {}
