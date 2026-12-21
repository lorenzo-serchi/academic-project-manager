/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resourcecomment;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resourcecomment.dto.ResourceCommentEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEventPublisher;

@Dependent
public class DebeziumResourceCommentEventPublisher
    extends AbstractDebeziumDomainEventPublisher<
        ResourceCommentIdExt, ResourceCommentEvent, ResourceCommentEventDto>
    implements ResourceCommentEventPublisher {

  @Inject
  DebeziumResourceCommentEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull ResourceCommentEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
