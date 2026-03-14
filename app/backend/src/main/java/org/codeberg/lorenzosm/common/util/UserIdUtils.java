/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.util;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class UserIdUtils {

  private final SpaceRepository spaceRepository;
  private final TeamRepository teamRepository;

  UserIdUtils(@Nonnull SpaceRepository spaceRepository, @Nonnull TeamRepository teamRepository) {
    this.spaceRepository = spaceRepository;
    this.teamRepository = teamRepository;
  }

  public @Nonnull UserId getForLeaderOfTeam(@Nonnull TeamId teamId) {
    return teamRepository
        .findById(teamId, NoLoadStrategy.instance())
        .orElseThrow(TeamNotFoundException::new)
        .getLeaderUserId();
  }

  public @Nonnull Set<UserId> getForTeamMembers(@Nonnull AssignmentId assignmentId) {
    return teamRepository
        .findByAssignment(assignmentId, Team.LoadStrategy.LOAD_WITH_MEMBERS)
        .orElseThrow(TeamNotFoundException::new)
        .getMembers()
        .stream()
        .map(TeamMember::getUserId)
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<UserId> getForTeamMembers(@Nonnull TeamId teamId) {
    return teamRepository
        .findById(teamId, Team.LoadStrategy.LOAD_WITH_MEMBERS)
        .orElseThrow(TeamNotFoundException::new)
        .getMembers()
        .stream()
        .map(TeamMember::getUserId)
        .collect(Collectors.toSet());
  }

  public @Nonnull UserId getForOrganizerOfSpace(@Nonnull SpaceId spaceId) {
    return spaceRepository
        .findById(spaceId, NoLoadStrategy.instance())
        .orElseThrow(SpaceNotFoundException::new)
        .getOrganizerUserId();
  }
}
