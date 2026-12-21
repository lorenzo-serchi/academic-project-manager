/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.command;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageText;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TopicMessageCreation", description = "Payload to create a message in a topic.")
public record TopicMessageCreationRequest(
    // FIXME [api] topicId is not always necessary (e.g., when replying)
    @Schema(description = "Identifier of the topic.")
        @NotBlank(message = "{message.creation.topic_id.blank}")
        String topicId,
    @Schema(description = "Identifier of the message this will be a reply to.") @Nullable
        String parentMessageId,
    @Schema(description = "Text of the message.", required = true)
        @NotBlank(message = "{message.creation.text.blank}")
        @Size(max = TopicMessageText.MAX_LENGTH, message = "{message.creation.text.too_long}")
        String text) {}
