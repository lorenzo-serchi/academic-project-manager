/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.AssignmentDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.AssignmentScoreDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.services.task.internal.AssignmentEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Dependent
public class AssignmentMapper {

  private static final Logger log = LoggerFactory.getLogger(AssignmentMapper.class);
  private final TeamMapper teamMapper;
  private final SpaceMemberMapper spaceMemberMapper;

  @Inject
  AssignmentMapper(
      @Nonnull TeamMapper teamMapper,
      @Nonnull SpaceMemberMapper spaceMemberMapper) {
    this.teamMapper = teamMapper;
    this.spaceMemberMapper = spaceMemberMapper;
  }

  public @Nonnull AssignmentSummaryDto toSummaryAppDto(@Nonnull AssignmentEntityDto assignmentEntityDto){
    return AssignmentSummaryDto.newBuilder()
        .team(teamMapper.toSummaryAppDto(assignmentEntityDto.assignedTeam()))
        .progress(assignmentEntityDto.progress().getPercentage())
        .score(mapScore(assignmentEntityDto.score()))
        .published(assignmentEntityDto.published())
        .lastActiveAt(assignmentEntityDto.lastActiveAt())
        .build();
  }

  public @Nonnull AssignmentSummaryDto toSummaryAppDto(
      @Nonnull AssignmentProgress progress,
      @Nullable AssignmentScore score,
      boolean published,
      @Nonnull Instant lastActiveAt,
      @Nonnull Team team,
      @Nullable User teamLeaderUser) {
    return AssignmentSummaryDto.newBuilder()
        .team(teamMapper.toSummaryAppDto(team, teamLeaderUser))
        .progress(progress.getPercentage())
        .score(score != null ? mapScore(score) : null)
        .published(published)
        .lastActiveAt(lastActiveAt)
        .build();
  }

  public @Nonnull AssignmentDto toAppDto(
      @Nonnull Assignment assignment,
      @Nonnull SpaceId spaceId,
      @Nonnull Team assignedTeam,
      @Nonnull Set<SpaceMember> advisors,
      @Nonnull Set<User> advisorUsers,
      @Nonnull Set<TeamMember> teamMembers,
      @Nonnull Set<User> teamMemberUsers) {
    final var assignmentDto = AssignmentDto.newBuilder();

    // map advisors
    final Set<SpaceMemberSummaryDto> advisorSummaries = new HashSet<>();
    for (SpaceMember advisor : advisors) {
      final User advisorUser =
          advisorUsers.stream()
              .filter(u -> u.getUserId().equals(advisor.getUserId()))
              .findFirst()
              .orElse(null);
      if (advisorUser == null) {
        log.warn(
            "No user found for advisor from the given users and advisors. "
                + "Not adding user information for the advisor.");
      }
      advisorSummaries.add(spaceMemberMapper.toSummaryAppDto(advisor, advisorUser));
    }
    assignmentDto.advisors(advisorSummaries);

    // map remaining parts
    return assignmentDto
        .team(teamMapper.toAppDto(assignedTeam, spaceId, teamMembers, teamMemberUsers))
        .progress(assignment.getProgress().getPercentage())
        .endedAt(assignment.getEndedAt())
        .score(assignment.getScore() != null ? mapScore(assignment.getScore()) : null)
        .published(assignment.isPublished())
        .lastActiveAt(assignment.getLastActiveAt())
        .createdAt(assignment.getCreatedAt())
        .build();
  }

  private @Nonnull AssignmentScoreDto mapScore(@Nonnull AssignmentScore score) {
    return AssignmentScoreDto.newBuilder()
        .value(score.getValue())
        .honors(score.getHonors())
        .build();
  }
}

