/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberCursor;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberSummaryDto;
import org.codeberg.lorenzosm.core.application.services.spacemember.internal.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class SpaceMemberMapper extends AbstractMapperImpl<SpaceMemberEntityDto, SpaceMemberDto> {

  private final SpaceRoleMapper spaceRoleMapper;
  private final UserMapper userMapper;

  @Inject
  SpaceMemberMapper(
      @Nonnull CursorMapper<SpaceMember, SpaceMemberCursor> cursorMapper,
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
        .about(spaceMember.getAbout() != null ? spaceMember.getAbout().getText() : null)
        .joinedAt(spaceMember.getJoinedAt())
        .maxAdvisableTasks(spaceMember.getMaxAdvisableTasks())
        .activelyAdvisedTasksCount(spaceMember.getActivelyAdvisedTasksCount())
        .build();
  }

  public @Nonnull SpaceMemberSummaryDto toSummaryAppDto(
      @Nonnull SpaceMember spaceMember, @Nullable User user) {
    return SpaceMemberSummaryDto.newBuilder()
        .id(spaceMember.getSpaceMemberId().asString())
        .role(spaceRoleMapper.toDto(spaceMember.getRole()))
        .user(user != null ? userMapper.toSummaryAppDto(user) : null)
        .build();
  }

  @Override
  public @Nonnull SpaceMemberDto toListableAppDto(
      @Nonnull SpaceMemberEntityDto spaceMemberEntityDto) {
    return SpaceMemberDto.newBuilder()
        .id(spaceMemberEntityDto.spaceMemberId().asString())
        .spaceId(spaceMemberEntityDto.spaceId().asString())
        .role(spaceRoleMapper.toDto(spaceMemberEntityDto.role()))
        .user(userMapper.toListableAppDto(spaceMemberEntityDto.user()))
        .maxAdvisableTasks(spaceMemberEntityDto.maxAdvisableTasks())
        .activelyAdvisedTasksCount(spaceMemberEntityDto.activelyAdvisableTasks())
        .joinedAt(spaceMemberEntityDto.joinedAt())
        .build();
  }

  public @Nonnull SpaceMemberSummaryDto toSummaryAppDto(
      @Nonnull SpaceMemberEntityDto spaceMemberEntityDto) {
    return SpaceMemberSummaryDto.newBuilder()
        .id(spaceMemberEntityDto.spaceMemberId().asString())
        .role(spaceRoleMapper.toDto(spaceMemberEntityDto.role()))
        .user(userMapper.toListableAppDto(spaceMemberEntityDto.user()))
        .build();
  }
}
