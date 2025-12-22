/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.messaging;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.event.Event;
import java.util.Set;
import java.util.function.Function;
import org.codeberg.lorenzosm.common.adapters.messaging.dto.DomainEventDto;
import org.codeberg.lorenzosm.common.adapters.messaging.dto.OutboxEvent;
import org.codeberg.lorenzosm.common.domain.model.EntityId;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEventPublisher;

public abstract class AbstractDebeziumDomainEventPublisher<I extends EntityId, E extends DomainEvent<I>, D extends DomainEventDto> implements
    DomainEventPublisher<I, E> {

  private final Event<ExportedEvent<?, ?>> eventExporter;
  private final Function<E, D> eventMapper;

  protected AbstractDebeziumDomainEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull Function<E, D> eventMapper) {
    this.eventExporter = eventExporter;
    this.eventMapper = eventMapper;
  }

  @Override
  public final void publish(@Nonnull E event) {
    final DomainEventDto eventDto = eventMapper.apply(event);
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
