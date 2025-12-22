/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.topic;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.adapters.messaging.topic.dto.MessageCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.topic.dto.TopicEventDto;
import org.codeberg.lorenzosm.core.domain.model.topic.events.MessageCreated;
import org.codeberg.lorenzosm.core.domain.model.topic.events.TopicEvent;

@Dependent
public class TopicEventMapper {

  public @Nonnull TopicEventDto toDto(@Nonnull TopicEvent topicEvent) {
    return switch (topicEvent) {
      case MessageCreated messageCreated -> toDto(messageCreated);
    };
  }

  private @Nonnull MessageCreatedDto toDto(@Nonnull MessageCreated messageCreated) {
    final String parentMessageId;
    if (messageCreated.parentMessageId() != null) {
      parentMessageId = messageCreated.parentMessageId().asString();
    } else {
      parentMessageId = null;
    }

    final var payload =
        new MessageCreatedDto.Payload(
            parentMessageId,
            messageCreated.messageText().getText(),
            messageCreated.userId().asString());
    return new MessageCreatedDto(
        messageCreated.id(),
        messageCreated.timestamp(),
        messageCreated.aggregateId().asString(),
        payload);
  }
}
