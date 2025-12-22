/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.messaging.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.core.adapters.messaging.spacemember.dto.SpaceMemberCreatedDto;
import org.codeberg.lorenzosm.core.adapters.messaging.spacemember.dto.SpaceMemberCreatedDto.Payload;
import org.codeberg.lorenzosm.core.adapters.messaging.spacemember.dto.SpaceMemberEventDto;
import org.codeberg.lorenzosm.core.application.mappers.SpaceRoleMapper;
import org.codeberg.lorenzosm.core.domain.model.spacemember.events.SpaceMemberCreated;
import org.codeberg.lorenzosm.core.domain.model.spacemember.events.SpaceMemberEvent;

@Dependent
public class SpaceMemberEventMapper {

  private final SpaceRoleMapper spaceRoleMapper;

  @Inject
  SpaceMemberEventMapper(@Nonnull SpaceRoleMapper spaceRoleMapper) {
    this.spaceRoleMapper = spaceRoleMapper;
  }

  public @Nonnull SpaceMemberEventDto toDto(@Nonnull SpaceMemberEvent event) {
    return switch (event) {
      case SpaceMemberCreated spaceMemberCreated -> toDto(spaceMemberCreated);
    };
  }

  private @Nonnull SpaceMemberCreatedDto toDto(@Nonnull SpaceMemberCreated event) {
    final SpaceMemberCreatedDto.Payload payload =
        new Payload(
            event.spaceId().toString(),
            spaceRoleMapper.toDto(event.role()),
            event.userId().asString());

    return new SpaceMemberCreatedDto(
        event.id(), event.timestamp(), event.aggregateId().asString(), payload);
  }
}
