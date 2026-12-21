/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging;

import io.quarkus.runtime.Startup;
import jakarta.annotation.Nonnull;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.DomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.MessageExistsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// FIXME [portability] this uses a Quarkus specific annotation (@Startup)
//  (see: https://quarkus.io/guides/cdi-reference#startup_event)

/** Dispatcher for domain event DTOs to the registered event handlers. */
@Startup
@ApplicationScoped
public class DomainEventDispatcher {

  private static final Logger log = LoggerFactory.getLogger(DomainEventDispatcher.class);
  private final Instance<DomainEventHandlers> eligibleHandlers;
  private final EventProcessor eventProcessor;
  private final Set<DomainEventHandler<?>> handlers;

  @Inject
  public DomainEventDispatcher(
      @Nonnull Instance<DomainEventHandlers> eligibleHandlers,
      @Nonnull EventProcessor eventProcessor) {
    this.eligibleHandlers = eligibleHandlers;
    this.eventProcessor = eventProcessor;
    this.handlers = new HashSet<>();
  }

  // FIXME [performance] can dispatch concurrently
  public <T extends DomainEventDto> void dispatch(@Nonnull T event) {
    for (DomainEventHandler<?> handler : handlers) {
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
    final List<DomainEventHandler<?>> eventHandlers =
        eligibleHandlers.stream().flatMap(h -> h.getHandlers().stream()).toList();
    for (DomainEventHandler<?> eventHandler : eventHandlers) {
      boolean exists = !handlers.add(eventHandler);
      if (exists) {
        throw new IllegalStateException("Duplicate event handler detected: " + eventHandler);
      }
    }
  }
}
