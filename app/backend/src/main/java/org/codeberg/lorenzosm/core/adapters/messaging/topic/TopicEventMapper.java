/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.topic;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.topic.dto.MessageCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.topic.dto.TopicEventDto;
import org.codeberg.lorenzosm.core.domain.model.topic.TopicId;
import org.codeberg.lorenzosm.core.domain.model.topic.events.MessageCreated;
import org.codeberg.lorenzosm.core.domain.model.topic.events.TopicEvent;

@Dependent
public class TopicEventMapper implements DomainEventMapper<TopicId, TopicEvent, TopicEventDto> {

  @Override
  public @Nonnull TopicEventDto toDto(@Nonnull TopicEvent topicEvent) {
    return switch (topicEvent) {
      case MessageCreated messageCreated -> serializeEvent(messageCreated);
    };
  }

  private @Nonnull MessageCreatedDto serializeEvent(@Nonnull MessageCreated messageCreated) {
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
