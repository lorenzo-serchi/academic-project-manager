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
    name = "TopicCapabilities",
    description = "Actions a user is able to perform on a given topic.",
    readOnly = true)
public record TopicCapabilitiesDto(
    @Schema(description = "Whether the user can post a message on the topic.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canPost,
    @Schema(description = "Whether the user can change the title of the topic.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeTitle,
    @Schema(description = "Whether the user can change the body of the topic.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeBody,
    @Schema(description = "Whether the user can change the urgency of the topic.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeUrgency,
    @Schema(description = "Whether the user can lock the topic.", readOnly = true) @Valid @NotNull
        CapabilityDto canLock,
    @Schema(description = "Whether the user can unlock the topic.", readOnly = true) @Valid @NotNull
        CapabilityDto canUnlock,
    @Schema(description = "Whether the user can assign labels to the topic.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canAddLabels,
    @Schema(
            description = "Whether the user can remove the labels assigned to the topic.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canRemoveLabels) {}
