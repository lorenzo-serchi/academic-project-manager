/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.announcement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.announcement.event.AnnouncementCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.announcement.event.AnnouncementEventDto;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;
import org.codeberg.lorenzosm.core.domain.model.announcement.events.AnnouncementCreated;
import org.codeberg.lorenzosm.core.domain.model.announcement.events.AnnouncementEvent;

@Dependent
public class AnnouncementEventMapper
    implements DomainEventMapper<AnnouncementId, AnnouncementEvent, AnnouncementEventDto> {

  @Override
  public @Nonnull AnnouncementEventDto toDto(@Nonnull AnnouncementEvent event) {
    return switch (event) {
      case AnnouncementCreated announcementCreated -> serializeEvent(announcementCreated);
    };
  }

  private @Nonnull AnnouncementCreatedDto serializeEvent(
      @Nonnull AnnouncementCreated announcementCreated) {
    final var payload =
        new AnnouncementCreatedDto.Payload(
            announcementCreated.title().getText(),
            announcementCreated.spaceId().asString(),
            announcementCreated.spaceName().getText());
    return new AnnouncementCreatedDto(
        announcementCreated.id(),
        announcementCreated.timestamp(),
        announcementCreated.aggregateId().asString(),
        payload);
  }
}
