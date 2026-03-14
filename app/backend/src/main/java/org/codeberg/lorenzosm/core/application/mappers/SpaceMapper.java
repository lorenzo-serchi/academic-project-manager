/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceDto;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceSummaryDto;
import org.codeberg.lorenzosm.core.application.services.space.internal.SpaceEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.user.User;

/** Implementation note: this is a Fragile Base Class. */
@Dependent
public class SpaceMapper extends AbstractMapperImpl<SpaceEntityDto, SpaceSummaryDto> {

  private final UserMapper userMapper;

  @Inject
  SpaceMapper(
      @Nonnull CursorMapper<Space, SpaceCursor> cursorMapper, @Nonnull UserMapper userMapper) {
    super(cursorMapper);
    this.userMapper = userMapper;
  }

  @Override
  public @Nonnull SpaceSummaryDto toListableAppDto(@Nonnull SpaceEntityDto spaceEntityDto) {
    return SpaceSummaryDto.newBuilder()
        .id(spaceEntityDto.spaceId().asString())
        .name(spaceEntityDto.name().getText())
        .descriptionSummary(spaceEntityDto.descriptionSummary())
        .locked(spaceEntityDto.locked())
        .discoverable(spaceEntityDto.discoverable())
        .createdAt(spaceEntityDto.createdAt())
        .organizer(userMapper.toListableAppDto(spaceEntityDto.organizer()))
        .build();
  }

  public @Nonnull SpaceDto toAppDto(@Nonnull Space space, @Nonnull User organizer) {
    return SpaceDto.newBuilder()
        .organizer(userMapper.toSummaryAppDto(organizer))
        .id(space.getSpaceId().asString())
        .name(toAppDto(space.getName()))
        .description(space.getDescription().getText())
        .locked(space.isLocked())
        .discoverable(space.isDiscoverable())
        .membersCount(space.getMembersCount())
        .createdAt(space.getCreatedAt())
        .build();
  }

  /**
   * Implementation note: avoid overriding this method, as {@link #toAppDto(Space, User)} depends on
   * it.
   */
  public @Nonnull String toAppDto(@Nonnull SpaceName spaceName) {
    return spaceName.getText();
  }
}
