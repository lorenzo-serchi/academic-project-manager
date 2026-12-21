/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.space;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.space.dto.SpaceCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.space.dto.SpaceEventDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.events.SpaceCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.events.SpaceEvent;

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
