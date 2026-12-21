/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.function.Consumer;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.DomainEventDto;

public class DomainEventHandler<T extends DomainEventDto> {

  private final String aggregateType;
  private final Class<T> eventClass;
  private final Consumer<T> handler;
  private final String subscriberId;

  public DomainEventHandler(
      @Nonnull String aggregateType,
      @Nonnull Class<T> eventClass,
      @Nonnull Consumer<T> handler,
      @Nonnull String subscriberId) {
    this.aggregateType = Objects.requireNonNull(aggregateType);
    this.eventClass = Objects.requireNonNull(eventClass);
    this.handler = Objects.requireNonNull(handler);
    this.subscriberId = Objects.requireNonNull(subscriberId);
  }

  public boolean handles(@Nonnull DomainEventDto event) {
    return aggregateType.equals(event.aggregateType()) && eventClass.isInstance(event);
  }

  public void handle(@Nonnull DomainEventDto event) {
    handler.accept(eventClass.cast(event));
  }

  public @Nonnull String getSubscriberId() {
    return subscriberId;
  }

  @Override
  public int hashCode() {
    return Objects.hash(aggregateType, eventClass, handler, subscriberId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof DomainEventHandler<?> that)) return false;
    return Objects.equals(aggregateType, that.aggregateType)
        && Objects.equals(eventClass, that.eventClass)
        && Objects.equals(handler, that.handler)
        && Objects.equals(subscriberId, that.subscriberId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", DomainEventHandler.class.getSimpleName() + "[", "]")
        .add("aggregateType='" + aggregateType + "'")
        .add("eventClass=" + eventClass)
        .add("subscriberId='" + subscriberId + "'")
        .toString();
  }
}
