/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.resourcecomment;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.resourcecomment.dto.ResourceCommentEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEventPublisher;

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
