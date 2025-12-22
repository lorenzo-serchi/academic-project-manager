/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.messaging;

import jakarta.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import org.codeberg.lorenzosm.common.adapters.messaging.dto.DomainEventDto;

/** Handlers for a subscriber id specific to an aggregate type. */
public class EventHandlers {

  private final List<EventHandler<?>> handlers;

  private EventHandlers(@Nonnull List<EventHandler<?>> handlers) {
    this.handlers = List.copyOf(handlers);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public List<EventHandler<?>> getHandlers() {
    return handlers;
  }

  public static class Builder {

    private final List<EventHandler<?>> handlers = new ArrayList<>();
    private String aggregateType;
    private String subscriberId = UUID.randomUUID().toString();

    private Builder() {
    }

    public Builder forAggregateType(@Nonnull String aggregateType) {
      this.aggregateType = aggregateType;
      return this;
    }

    public Builder withSubscriberId(@Nonnull String subscriberId) {
      this.subscriberId = subscriberId;
      return this;
    }

    public <T extends DomainEventDto> Builder onEvent(
        @Nonnull Class<T> eventClass, @Nonnull Consumer<T> handler) {
      handlers.add(new EventHandler<>(aggregateType, eventClass, handler, subscriberId));
      return this;
    }

    public EventHandlers build() {
      return new EventHandlers(handlers);
    }
  }
}
