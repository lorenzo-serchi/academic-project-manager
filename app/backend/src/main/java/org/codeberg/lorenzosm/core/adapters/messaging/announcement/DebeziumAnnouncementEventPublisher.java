/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.announcement;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import org.codeberg.lorenzosm.core.adapters.messaging.announcement.event.AnnouncementEventDto;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;
import org.codeberg.lorenzosm.core.domain.model.announcement.events.AnnouncementEvent;

@Dependent
class DebeziumAnnouncementEventPublisher
    extends AbstractDebeziumDomainEventPublisher<
        AnnouncementId, AnnouncementEvent, AnnouncementEventDto>
    implements AnnouncementEventPublisher {

  @Inject
  DebeziumAnnouncementEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull AnnouncementEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
