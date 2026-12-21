/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.assignment;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.assignment.dto.AssignmentEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentEventPublisher;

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
