/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.announcement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.announcement.event.AnnouncementCreatedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.announcement.event.AnnouncementCreatedDto.Payload;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.announcement.event.AnnouncementEventDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.announcement.event.AnnouncementTombstonedDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.events.AnnouncementCreated;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.events.AnnouncementEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.events.AnnouncementTombstoned;

@ApplicationScoped
public class AnnouncementEventMapper
    implements DomainEventMapper<AnnouncementIdExt, AnnouncementEvent, AnnouncementEventDto> {

  @Override
  public @Nonnull AnnouncementEventDto toDto(@Nonnull AnnouncementEvent event) {
    return switch (event) {
      case AnnouncementCreated announcementCreated -> serializeEvent(announcementCreated);
      case AnnouncementTombstoned announcementTombstoned -> serializeEvent(announcementTombstoned);
    };
  }

  private @Nonnull AnnouncementCreatedDto serializeEvent(
      @Nonnull AnnouncementCreated announcementCreated) {
    return new AnnouncementCreatedDto(
        announcementCreated.id(),
        announcementCreated.timestamp(),
        announcementCreated.aggregateId().toString(),
        new Payload(
            announcementCreated.title().getText(),
            announcementCreated.spaceId().toString(),
            announcementCreated.spaceName().getText()));
  }

  private @Nonnull AnnouncementTombstonedDto serializeEvent(
      @Nonnull AnnouncementTombstoned announcementTombstoned) {
    return new AnnouncementTombstonedDto(
        announcementTombstoned.id(),
        announcementTombstoned.timestamp(),
        announcementTombstoned.aggregateId().toString());
  }
}
