/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topic;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.topic.dto.TopicEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events.TopicEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events.TopicEventPublisher;

@Dependent
class DebeziumTopicEventPublisher
    extends AbstractDebeziumDomainEventPublisher<TopicIdExt, TopicEvent, TopicEventDto>
    implements TopicEventPublisher {

  @Inject
  DebeziumTopicEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull TopicEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
