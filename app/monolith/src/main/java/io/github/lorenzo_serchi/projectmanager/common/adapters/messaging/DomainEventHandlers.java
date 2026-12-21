/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging;

import jakarta.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.DomainEventDto;

/** Handlers for a subscriber id specific to an aggregate type. */
public class DomainEventHandlers {

  private final List<DomainEventHandler<?>> handlers;

  private DomainEventHandlers(@Nonnull List<DomainEventHandler<?>> handlers) {
    this.handlers = List.copyOf(handlers);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public List<DomainEventHandler<?>> getHandlers() {
    return handlers;
  }

  public static class Builder {

    private final List<DomainEventHandler<?>> handlers = new ArrayList<>();
    private String aggregateType;
    private String subscriberId = UUID.randomUUID().toString();

    private Builder() {}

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
      final String handlerId = subscriberId + "-" + UUID.randomUUID().toString().substring(0, 8);
      handlers.add(new DomainEventHandler<>(aggregateType, eventClass, handler, handlerId));
      return this;
    }

    public DomainEventHandlers build() {
      return new DomainEventHandlers(handlers);
    }
  }
}
