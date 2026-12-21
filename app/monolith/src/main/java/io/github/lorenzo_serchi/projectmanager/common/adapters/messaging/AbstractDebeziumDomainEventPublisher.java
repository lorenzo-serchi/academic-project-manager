/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.event.Event;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.DomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.OutboxEvent;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEvent;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventPublisher;

public abstract class AbstractDebeziumDomainEventPublisher<
        I extends EntityIdExt, E extends DomainEvent<I>, D extends DomainEventDto>
    implements DomainEventPublisher<I, E> {

  private final Event<ExportedEvent<?, ?>> eventExporter;
  private final DomainEventMapper<I, E, D> eventMapper;

  protected AbstractDebeziumDomainEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull DomainEventMapper<I, E, D> eventMapper) {
    this.eventExporter = eventExporter;
    this.eventMapper = eventMapper;
  }

  @Override
  public final void publish(@Nonnull E event) {
    final DomainEventDto eventDto = eventMapper.toDto(event);
    final OutboxEvent outboxEvent = new OutboxEvent(eventDto);
    eventExporter.fire(outboxEvent);
  }

  @Override
  public final void publish(@Nonnull Set<E> events) {
    for (E event : events) {
      publish(event);
    }
  }
}
