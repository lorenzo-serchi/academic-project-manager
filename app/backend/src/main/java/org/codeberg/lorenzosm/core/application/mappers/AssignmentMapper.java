/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.HashSet;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentCursor;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentDto;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberSummaryDto;
import org.codeberg.lorenzosm.core.application.services.assignment.internal.AssignmentEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Dependent
public class AssignmentMapper
    extends AbstractMapperImpl<AssignmentEntityDto, AssignmentSummaryDto> {

  private static final Logger log = LoggerFactory.getLogger(AssignmentMapper.class);
  private final TeamMapper teamMapper;
  private final SpaceMemberMapper spaceMemberMapper;
  private final AssignmentScoreMapper assignmentScoreMapper;

  @Inject
  AssignmentMapper(
      @Nonnull CursorMapper<Assignment, AssignmentCursor> cursorMapper,
      @Nonnull TeamMapper teamMapper,
      @Nonnull SpaceMemberMapper spaceMemberMapper,
      @Nonnull AssignmentScoreMapper assignmentScoreMapper) {
    super(cursorMapper);
    this.teamMapper = teamMapper;
    this.spaceMemberMapper = spaceMemberMapper;
    this.assignmentScoreMapper = assignmentScoreMapper;
  }

  public @Nonnull AssignmentSummaryDto toSummaryAppDto(
      @Nonnull AssignmentEntityDto assignmentEntityDto) {
    return AssignmentSummaryDto.newBuilder()
        .id(assignmentEntityDto.assignmentId().asString())
        .team(teamMapper.toListableAppDto(assignmentEntityDto.assignedTeam()))
        .progress(assignmentEntityDto.progress().getPercentage())
        .score(
            assignmentEntityDto.score() != null
                ? assignmentScoreMapper.toDto(assignmentEntityDto.score())
                : null)
        .published(assignmentEntityDto.published())
        .lastActiveAt(assignmentEntityDto.lastActiveAt())
        .build();
  }

  public @Nonnull AssignmentSummaryDto toSummaryAppDto(
      @Nonnull Assignment assignment, @Nonnull Team team, @Nullable User teamLeaderUser) {
    return AssignmentSummaryDto.newBuilder()
        .id(assignment.getAssignmentId().asString())
        .team(teamMapper.toSummaryAppDto(team, teamLeaderUser))
        .progress(assignment.getProgress().getPercentage())
        .score(
            assignment.getScore() != null
                ? assignmentScoreMapper.toDto(assignment.getScore())
                : null)
        .published(assignment.isPublished())
        .lastActiveAt(assignment.getLastActiveAt())
        .build();
  }

  public @Nonnull AssignmentDto toAppDto(
      @Nonnull Assignment assignment,
      @Nonnull Task task,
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
        .id(assignment.getAssignmentId().asString())
        .taskId(task.getTaskId().asString())
        .taskTitle(task.getTitle().getText())
        .team(
            teamMapper.toAppDto(
                assignedTeam, assignment.getSpaceId(), teamMembers, teamMemberUsers))
        .progress(assignment.getProgress().getPercentage())
        .endedAt(assignment.getEndedAt())
        .score(
            assignment.getScore() != null
                ? assignmentScoreMapper.toDto(assignment.getScore())
                : null)
        .published(assignment.isPublished())
        .lastActiveAt(assignment.getLastActiveAt())
        .createdAt(assignment.getCreatedAt())
        .build();
  }

  @Override
  public @Nonnull AssignmentSummaryDto toListableAppDto(@Nonnull AssignmentEntityDto entityDto) {
    return AssignmentSummaryDto.newBuilder()
        .id(entityDto.assignmentId().asString())
        .team(teamMapper.toListableAppDto(entityDto.assignedTeam()))
        .progress(entityDto.progress().getPercentage())
        .score(entityDto.score() != null ? assignmentScoreMapper.toDto(entityDto.score()) : null)
        .published(entityDto.published())
        .lastActiveAt(entityDto.lastActiveAt())
        .build();
  }
}
