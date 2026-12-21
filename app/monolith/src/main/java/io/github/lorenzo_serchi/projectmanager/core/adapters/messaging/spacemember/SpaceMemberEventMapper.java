/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.DomainEventMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.spacemember.dto.SpaceMemberCreatedDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.spacemember.dto.SpaceMemberEventDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.SpaceRoleMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events.SpaceMemberCreated;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events.SpaceMemberEvent;

@ApplicationScoped
public class SpaceMemberEventMapper
    implements DomainEventMapper<SpaceMemberIdExt, SpaceMemberEvent, SpaceMemberEventDto> {

  private final SpaceRoleMapper spaceRoleMapper;

  @Inject
  SpaceMemberEventMapper(@Nonnull SpaceRoleMapper spaceRoleMapper) {
    this.spaceRoleMapper = spaceRoleMapper;
  }

  @Override
  public @Nonnull SpaceMemberEventDto toDto(@Nonnull SpaceMemberEvent event) {
    return switch (event) {
      case SpaceMemberCreated spaceMemberCreated -> serializeEvent(spaceMemberCreated);
    };
  }

  private @Nonnull SpaceMemberCreatedDto serializeEvent(@Nonnull SpaceMemberCreated event) {
    return new SpaceMemberCreatedDto(
        event.id(),
        event.timestamp(),
        event.aggregateId().toString(),
        new SpaceMemberCreatedDto.Payload(
            event.spaceId().toString(),
            event.spaceName().getText(),
            spaceRoleMapper.toDto(event.role()),
            event.userId().toString()));
  }
}
