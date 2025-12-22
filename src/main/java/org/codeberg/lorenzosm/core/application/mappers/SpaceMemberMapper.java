/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberSummaryDto;
import org.codeberg.lorenzosm.core.application.services.spacemember.internal.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class SpaceMemberMapper extends
    AbstractMapperImpl<SpaceMemberEntityDto, SpaceMemberSummaryDto> {

  private final SpaceRoleMapper spaceRoleMapper;
  private final UserMapper userMapper;

  @Inject
  SpaceMemberMapper(
      @Nonnull CursorMapper cursorMapper,
      @Nonnull SpaceRoleMapper spaceRoleMapper,
      @Nonnull UserMapper userMapper) {
    super(cursorMapper);
    this.spaceRoleMapper = spaceRoleMapper;
    this.userMapper = userMapper;
  }

  public @Nonnull SpaceMemberDto toAppDto(
      @Nonnull SpaceMember spaceMember, @Nonnull User user, @Nonnull SpaceId spaceId) {
    return SpaceMemberDto.newBuilder()
        .id(spaceMember.getSpaceMemberId().asString())
        .spaceId(spaceId.asString())
        .role(spaceRoleMapper.toDto(spaceMember.getRole()))
        .user(userMapper.toSummaryAppDto(user))
        .joinedAt(spaceMember.getJoinedAt())
        .maxAdvisableTasks(spaceMember.getMaxAdvisableTasks())
        .activelyAdvisedTasksCount(spaceMember.getActivelyAdvisedTasksCount())
        .build();
  }

  public @Nonnull SpaceMemberSummaryDto toSummaryAppDto(
      @Nonnull SpaceMember spaceMember, @Nullable User user) {
    final var spaceMemberSummaryDto = SpaceMemberSummaryDto.newBuilder();

    if (user != null) {
      spaceMemberSummaryDto.user(userMapper.toSummaryAppDto(user));
    }

    return spaceMemberSummaryDto
        .id(spaceMember.getSpaceMemberId().asString())
        .role(spaceRoleMapper.toDto(spaceMember.getRole()))
        .build();
  }

  @Override
  public @Nonnull SpaceMemberSummaryDto toSummaryAppDto(@Nonnull SpaceMemberEntityDto entityDto) {
    final var appDto = SpaceMemberSummaryDto.newBuilder();

    if (entityDto.spaceMemberId() != null) {
      appDto.id(entityDto.spaceMemberId().asString());
    }
    if (entityDto.role() != null) {
      appDto.role(spaceRoleMapper.toDto(entityDto.role()));
    }
    if (entityDto.user() != null) {
      appDto.user(userMapper.toSummaryAppDto(entityDto.user()));
    }
    return appDto.build();
  }
}
