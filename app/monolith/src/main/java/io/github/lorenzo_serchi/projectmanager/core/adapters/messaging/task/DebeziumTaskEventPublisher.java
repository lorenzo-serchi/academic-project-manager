/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.task.dto.TaskEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskEventPublisher;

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
