/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topicmessage;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topicmessage.dto.TopicMessageEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.events.TopicMessageEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.events.TopicMessageEventPublisher;

@Dependent
public class DebeziumTopicMessageEventPublisher
    extends AbstractDebeziumDomainEventPublisher<
        TopicMessageIdExt, TopicMessageEvent, TopicMessageEventDto>
    implements TopicMessageEventPublisher {

  @Inject
  DebeziumTopicMessageEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull TopicMessageEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
