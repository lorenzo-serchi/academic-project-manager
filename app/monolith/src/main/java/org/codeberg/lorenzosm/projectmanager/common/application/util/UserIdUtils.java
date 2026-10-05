/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.application.util;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamSpecification.teamIsAssignedToAssignmentWithId;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.exceptions.SpaceException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team.TeamLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

@Dependent
public class UserIdUtils {

  private final SpaceRepository spaceRepository;
  private final TeamRepository teamRepository;

  UserIdUtils(@Nonnull SpaceRepository spaceRepository, @Nonnull TeamRepository teamRepository) {
    this.spaceRepository = spaceRepository;
    this.teamRepository = teamRepository;
  }

  public @Nonnull UserIdExt getForLeaderOfTeam(@Nonnull TeamIdExt teamId) {
    return teamRepository
        .loadById(teamId)
        .orElseThrow(() -> TeamException.ofNotFound(teamId))
        .getLeaderUserId();
  }

  public @Nonnull Set<UserIdExt> getForTeamMembers(@Nonnull AssignmentIdExt assignmentId) {
    return teamRepository
        .loadBy(
            teamIsAssignedToAssignmentWithId(assignmentId),
            Loading.with(TeamLoadableField.MEMBERS).build())
        .orElseThrow(TeamException::ofNotFound)
        .getMembers()
        .stream()
        .map(TeamMember::getUserId)
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<UserIdExt> getForTeamMembers(@Nonnull TeamIdExt teamId) {
    return teamRepository
        .loadById(teamId, Loading.with(TeamLoadableField.MEMBERS).build())
        .orElseThrow(() -> TeamException.ofNotFound(teamId))
        .getMembers()
        .stream()
        .map(TeamMember::getUserId)
        .collect(Collectors.toSet());
  }

  public @Nonnull UserIdExt getForOrganizerOfSpace(@Nonnull SpaceIdExt spaceId) {
    return spaceRepository
        .loadById(spaceId)
        .orElseThrow(() -> SpaceException.ofNotFound(spaceId))
        .getOrganizerUserId();
  }
}
