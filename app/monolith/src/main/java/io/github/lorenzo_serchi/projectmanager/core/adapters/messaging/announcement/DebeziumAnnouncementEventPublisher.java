/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement;

import io.debezium.outbox.quarkus.ExportedEvent;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.AbstractDebeziumDomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement.event.AnnouncementEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events.AnnouncementEvent;

@Dependent
class DebeziumAnnouncementEventPublisher
    extends AbstractDebeziumDomainEventPublisher<
        AnnouncementIdExt, AnnouncementEvent, AnnouncementEventDto>
    implements AnnouncementEventPublisher {

  @Inject
  DebeziumAnnouncementEventPublisher(
      @Nonnull Event<ExportedEvent<?, ?>> eventExporter,
      @Nonnull AnnouncementEventMapper eventMapper) {
    super(eventExporter, eventMapper);
  }
}
