/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.out;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record TopicMessageResponse(
    @Schema(description = "The topic message representation.") @NotNull @Valid
        TopicMessageDto message,
    @Schema(
            description = "Actions the current user is able to perform on the topic message.",
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        @Valid
        TopicMessageCapabilitiesDto capabilities) {}
