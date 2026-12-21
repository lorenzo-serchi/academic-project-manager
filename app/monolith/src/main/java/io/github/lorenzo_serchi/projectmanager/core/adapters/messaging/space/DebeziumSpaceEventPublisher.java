/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.space;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.space.dto.SpaceEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.events.SpaceEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.events.SpaceEventPublisher;

@Dependent
class DebeziumSpaceEventPublisher
    extends AbstractDebeziumDomainEventPublisher<SpaceIdExt, SpaceEvent, SpaceEventDto>
    implements SpaceEventPublisher {

  @Inject
  DebeziumSpaceEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull SpaceEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
