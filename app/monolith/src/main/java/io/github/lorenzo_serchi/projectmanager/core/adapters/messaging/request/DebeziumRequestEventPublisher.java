/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.request.dto.RequestEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEventPublisher;

@Dependent
class DebeziumRequestEventPublisher
    extends AbstractDebeziumDomainEventPublisher<RequestIdExt, RequestEvent, RequestEventDto>
    implements RequestEventPublisher {

  @Inject
  DebeziumRequestEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull RequestEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
