/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.topicmessage;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.topicmessage.dto.TopicMessageEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.events.TopicMessageEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.events.TopicMessageEventPublisher;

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
