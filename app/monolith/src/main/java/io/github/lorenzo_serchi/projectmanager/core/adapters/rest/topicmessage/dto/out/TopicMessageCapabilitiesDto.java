/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TopicMessageCapabilities",
    description = "Actions a user is able to perform on a given topic message.",
    readOnly = true)
public record TopicMessageCapabilitiesDto(
    @Schema(description = "Whether the user can reply to the message.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canReply,
    @Schema(description = "Whether the user can change the message's text.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeText,
    @Schema(description = "Whether the user can delete the message.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canDelete) {}
