/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.space;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.adapters.messaging.DomainEventMapper;
import org.codeberg.lorenzosm.core.adapters.messaging.space.dto.SpaceCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.space.dto.SpaceCreatedDto.Payload;
import org.codeberg.lorenzosm.core.adapters.messaging.space.dto.SpaceEventDto;
import org.codeberg.lorenzosm.core.application.mappers.SpaceMapper;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.events.SpaceCreated;
import org.codeberg.lorenzosm.core.domain.model.space.events.SpaceEvent;

@Dependent
public class SpaceEventMapper implements DomainEventMapper<SpaceId, SpaceEvent, SpaceEventDto> {

  private final SpaceMapper spaceMapper;

  @Inject
  public SpaceEventMapper(@Nonnull SpaceMapper spaceMapper) {
    this.spaceMapper = spaceMapper;
  }

  @Override
  public @Nonnull SpaceEventDto toDto(@Nonnull SpaceEvent event) {
    return switch (event) {
      case SpaceCreated spaceCreated -> toDto(spaceCreated);
    };
  }

  private @Nonnull SpaceCreatedDto toDto(@Nonnull SpaceCreated event) {
    final SpaceCreatedDto.Payload payload = new Payload(spaceMapper.toAppDto(event.spaceName()));

    return new SpaceCreatedDto(
        event.id(), event.timestamp(), event.aggregateId().asString(), payload);
  }
}
