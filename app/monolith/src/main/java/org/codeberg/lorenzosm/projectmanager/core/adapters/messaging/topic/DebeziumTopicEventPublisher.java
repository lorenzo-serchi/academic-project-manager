/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.topic;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.topic.dto.TopicEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.events.TopicEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.events.TopicEventPublisher;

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
