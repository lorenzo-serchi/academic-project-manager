/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement.event.AnnouncementCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement.event.AnnouncementCreatedDto.Payload;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement.event.AnnouncementEventDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.announcement.event.AnnouncementTombstonedDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events.AnnouncementCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events.AnnouncementEvent;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events.AnnouncementTombstoned;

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
