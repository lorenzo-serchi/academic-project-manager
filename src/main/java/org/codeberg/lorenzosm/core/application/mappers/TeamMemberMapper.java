/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.HashSet;
import java.util.Set;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamMemberDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamMemberSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Implementation note: this is a Fragile Base Class. */
@Dependent
public class TeamMemberMapper {

  private static final Logger log = LoggerFactory.getLogger(TeamMemberMapper.class);
  private final UserMapper userMapper;

  public TeamMemberMapper(@Nonnull UserMapper userMapper) {
    this.userMapper = userMapper;
  }

  public @Nonnull Set<TeamMemberSummaryDto> toAppDto(
      @Nonnull Set<TeamMember> teamMembers, @Nonnull Set<User> teamMemberUsers) {
    final Set<TeamMemberSummaryDto> teamMemberSummaryDtos = new HashSet<>();
    for (TeamMember teamMember : teamMembers) {
      final User teamMemberUser =
          teamMemberUsers.stream()
              .filter(u -> u.getUserId().equals(teamMember.getUserId()))
              .findFirst()
              .orElse(null);
      if (teamMemberUser == null) {
        log.warn(
            "No user found for team member from the given users and team members. "
                + "Not adding user information.");
      }
      teamMemberSummaryDtos.add(toSummaryAppDto(teamMember, teamMemberUser));
    }
    return teamMemberSummaryDtos;
  }

  public @Nonnull TeamMemberDto toAppDto(
      @Nonnull TeamId teamId, @Nonnull TeamMember teamMember, @Nullable User user) {
    return TeamMemberDto.newBuilder()
        .user(userMapper != null ? userMapper.toSummaryAppDto(user) : null)
        .teamId(teamId.asString())
        .leader(teamMember.isLeader())
        .publishingConsent(teamMember.getPublishingConsent())
        .joinedAt(teamMember.getCreatedAt())
        .build();
  }

  private @Nonnull TeamMemberSummaryDto toSummaryAppDto(
      @Nonnull TeamMember teamMember, @Nullable User user) {
    return TeamMemberSummaryDto.newBuilder()
        .user(user != null ? userMapper.toSummaryAppDto(user) : null)
        .leader(teamMember.isLeader())
        .publishingConsent(teamMember.getPublishingConsent())
        .joinedAt(teamMember.getCreatedAt())
        .build();
  }
}
