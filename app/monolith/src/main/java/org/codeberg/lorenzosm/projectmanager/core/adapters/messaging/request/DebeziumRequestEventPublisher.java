/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.request;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.request.dto.RequestEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events.RequestEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.events.RequestEventPublisher;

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
