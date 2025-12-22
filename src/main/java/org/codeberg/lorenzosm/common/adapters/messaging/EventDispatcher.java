/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.messaging;

import io.quarkus.runtime.Startup;
import jakarta.annotation.Nonnull;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.messaging.dto.DomainEventDto;
import org.codeberg.lorenzosm.common.util.MessageExistsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// FIXME: [portability] this uses a Quarkus specific annotation (@Startup)
//  (see: https://quarkus.io/guides/cdi-reference#startup_event)

/** Dispatcher for domain event DTOs to the registered event handlers. */
@Startup
@ApplicationScoped
public class EventDispatcher {

  private static final Logger log = LoggerFactory.getLogger(EventDispatcher.class);
  private final Instance<EventHandlers> eligibleHandlers;
  private final EventProcessor eventProcessor;
  private final Set<EventHandler<?>> handlers;

  @Inject
  public EventDispatcher(
      @Nonnull Instance<EventHandlers> eligibleHandlers,
      @Nonnull EventProcessor eventProcessor) {
    this.eligibleHandlers = eligibleHandlers;
    this.eventProcessor = eventProcessor;
    this.handlers = new HashSet<>();
  }

  // FIXME [performance] can dispatch concurrently
  public <T extends DomainEventDto> void dispatch(@Nonnull T event) {
    for (EventHandler<?> handler : handlers) {
      if (handler.handles(event)) {
        try {
          eventProcessor.process(event, handler);
        } catch (MessageExistsException e) {
          log.warn(
              "Duplicate message detected: messageId={}, subscriberId={}.",
              event.id(),
              handler.getSubscriberId(),
              e);
        }
      }
    }
  }

  @PostConstruct
  public void registerHandlers() {
    final List<EventHandler<?>> eventHandlers = eligibleHandlers.stream()
        .flatMap(h -> h.getHandlers().stream())
        .toList();
    for (EventHandler<?> eventHandler : eventHandlers) {
      boolean exists = !handlers.add(eventHandler);
      if (exists) {
        throw new IllegalStateException(
            "Duplicate event handler detected: " + eventHandler);
      }
    }
  }
}
