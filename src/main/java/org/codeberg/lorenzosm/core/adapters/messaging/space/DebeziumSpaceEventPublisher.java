/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.space;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.core.adapters.messaging.space.dto.SpaceEventDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.events.SpaceEvent;
import org.codeberg.lorenzosm.core.domain.model.space.events.SpaceEventPublisher;

@Dependent
class DebeziumSpaceEventPublisher
    extends AbstractDebeziumDomainEventPublisher<SpaceId, SpaceEvent, SpaceEventDto>
    implements SpaceEventPublisher {

  @Inject
  DebeziumSpaceEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter, @Nonnull SpaceEventMapper eventMapper) {
    super(eventExporter, eventMapper::toDto);
  }
}
