/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.assignment;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.core.adapters.messaging.assignment.dto.AssignmentEventDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEvent;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEventPublisher;

@Dependent
class DebeziumAssignmentEventPublisher
    extends AbstractDebeziumDomainEventPublisher<AssignmentId, AssignmentEvent, AssignmentEventDto>
    implements AssignmentEventPublisher  {

  @Inject
  DebeziumAssignmentEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull AssignmentEventMapper eventMapper) {
    super(eventExporter, eventMapper::toDto);
  }
}
