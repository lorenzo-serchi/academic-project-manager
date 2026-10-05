/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.space;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.space.dto.SpaceCreatedDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.messaging.space.dto.SpaceEventDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.events.SpaceCreated;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.events.SpaceEvent;

@ApplicationScoped
public class SpaceEventMapper implements DomainEventMapper<SpaceIdExt, SpaceEvent, SpaceEventDto> {

  @Override
  public @Nonnull SpaceEventDto toDto(@Nonnull SpaceEvent event) {
    return switch (event) {
      case SpaceCreated spaceCreated -> serializeEvent(spaceCreated);
    };
  }

  private @Nonnull SpaceCreatedDto serializeEvent(@Nonnull SpaceCreated event) {
    return new SpaceCreatedDto(
        event.id(),
        event.timestamp(),
        event.aggregateId().toString(),
        new SpaceCreatedDto.Payload(event.spaceName().getText()));
  }
}
