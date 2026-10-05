/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.task;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.task.dto.TaskEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events.TaskEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.events.TaskEventPublisher;

@Dependent
class DebeziumTaskEventPublisher
    extends AbstractDebeziumDomainEventPublisher<TaskIdExt, TaskEvent, TaskEventDto>
    implements TaskEventPublisher {

  @Inject
  DebeziumTaskEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull TaskEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
