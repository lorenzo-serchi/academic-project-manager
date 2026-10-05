/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.topicmessage;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.topicmessage.dto.TopicMessageCreatedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.topicmessage.dto.TopicMessageEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.events.TopicMessageCreated;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.events.TopicMessageEvent;

@ApplicationScoped
class TopicMessageEventMapper
    implements DomainEventMapper<TopicMessageIdExt, TopicMessageEvent, TopicMessageEventDto> {

  @Override
  public @Nonnull TopicMessageEventDto toDto(@Nonnull TopicMessageEvent topicMessageEvent) {
    return switch (topicMessageEvent) {
      case TopicMessageCreated topicMessageCreated -> serializeEvent(topicMessageCreated);
    };
  }

  private @Nonnull TopicMessageCreatedDto serializeEvent(
      @Nonnull TopicMessageCreated messageCreated) {
    return new TopicMessageCreatedDto(
        messageCreated.id(),
        messageCreated.timestamp(),
        messageCreated.aggregateId().toString(),
        new TopicMessageCreatedDto.Payload(
            messageCreated.parentMessageId() != null
                ? messageCreated.parentMessageId().toString()
                : null,
            messageCreated.messageText().toString(),
            messageCreated.userId().toString()));
  }
}
