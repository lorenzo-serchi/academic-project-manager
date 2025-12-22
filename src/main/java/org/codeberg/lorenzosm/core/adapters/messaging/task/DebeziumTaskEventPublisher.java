/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.task;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.core.adapters.messaging.task.dto.TaskEventDto;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskEvent;
import org.codeberg.lorenzosm.core.domain.model.task.events.TaskEventPublisher;

@Dependent
class DebeziumTaskEventPublisher
    extends AbstractDebeziumDomainEventPublisher<TaskId, TaskEvent, TaskEventDto>
    implements TaskEventPublisher {

  @Inject
  DebeziumTaskEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull TaskEventMapper eventMapper) {
    super(eventExporter, eventMapper::toDto);
  }
}
