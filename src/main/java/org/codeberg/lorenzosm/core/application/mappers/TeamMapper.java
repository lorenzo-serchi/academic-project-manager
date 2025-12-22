/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamSummaryDto;
import org.codeberg.lorenzosm.core.application.services.team.internal.TeamEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class TeamMapper extends AbstractMapperImpl<TeamEntityDto, TeamSummaryDto> {

  private final TeamMemberMapper teamMemberMapper;
  private final UserMapper userMapper;

  @Inject
  TeamMapper(
      @Nonnull CursorMapper cursorMapper,
      @Nonnull TeamMemberMapper teamMemberMapper,
      @Nonnull UserMapper userMapper) {
    super(cursorMapper);
    this.teamMemberMapper = teamMemberMapper;
    this.userMapper = userMapper;
  }

  public @Nonnull TeamSummaryDto toSummaryAppDto(
      @Nonnull Team team,
      @Nullable User leaderUser) {
    return TeamSummaryDto.newBuilder()
        .id(team.getTeamId().asString())
        .leader(leaderUser != null ? userMapper.toSummaryAppDto(leaderUser) : null)
        .membersCount(team.getMembersCount())
        .verified(team.isVerified())
        .discoverable(team.isDiscoverable())
        .createdAt(team.getCreatedAt())
        .lastActiveAt(team.getLastActiveAt())
        .build();
  }

  public @Nonnull TeamDto toAppDto(
      @Nonnull Team team,
      @Nonnull SpaceId spaceId,
      @Nonnull Set<TeamMember> teamMembers,
      @Nonnull Set<User> teamMemberUsers) {
    return TeamDto.newBuilder()
        .id(team.getTeamId().asString())
        .spaceId(spaceId.asString())
        .members(teamMemberMapper.toAppDto(team.getTeamId(), teamMembers, teamMemberUsers))
        .membersCount(team.getMembersCount())
        .verified(team.isVerified())
        .discoverable(team.isDiscoverable())
        .createdAt(team.getCreatedAt())
        .lastActiveAt(team.getLastActiveAt())
        .build();
  }

  @Override
  public @Nonnull TeamSummaryDto toSummaryAppDto(@Nonnull TeamEntityDto teamEntityDto){
    final var teamSummaryAppDto = TeamSummaryDto.newBuilder();

    if (teamEntityDto.teamId() != null) {
      teamSummaryAppDto.id(teamEntityDto.teamId().asString());
    }
    if (teamEntityDto.leader() != null) {
      teamSummaryAppDto.leader(userMapper.toSummaryAppDto(teamEntityDto.leader()));
    }
    if(teamEntityDto.membersCount() != null){
      teamSummaryAppDto.membersCount(teamEntityDto.membersCount());
    }
    if (teamEntityDto.verified() != null) {
      teamSummaryAppDto.verified(teamEntityDto.verified());
    }
    if (teamEntityDto.discoverable() != null) {
      teamSummaryAppDto.discoverable(teamEntityDto.discoverable());
    }
    if (teamEntityDto.createdAt() != null) {
      teamSummaryAppDto.createdAt(teamEntityDto.createdAt());
    }

    return teamSummaryAppDto.build();
  }
}
