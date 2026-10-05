/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.assignment.dto.AssignmentEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventPublisher;

@Dependent
class DebeziumAssignmentEventPublisher
    extends AbstractDebeziumDomainEventPublisher<
        AssignmentIdExt, AssignmentEvent, AssignmentEventDto>
    implements AssignmentEventPublisher {

  @Inject
  DebeziumAssignmentEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull AssignmentEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
