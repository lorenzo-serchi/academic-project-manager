/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.DomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.MessageDeduplicationService;

@Dependent
public class EventProcessor {

  private final MessageDeduplicationService messageDeduplicationService;

  @Inject
  public EventProcessor(@Nonnull MessageDeduplicationService messageDeduplicationService) {
    this.messageDeduplicationService = messageDeduplicationService;
  }

  @Transactional
  public <T extends DomainEventDto> void process(
      @Nonnull T event, @Nonnull DomainEventHandler<?> handler) {
    handler.handle(event);
    messageDeduplicationService.markProcessed(event.id(), handler.getSubscriberId());
  }
}
