/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamFactory;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamException;

@Dependent
public class TeamDomainService {

  // TODO: there should be a limit to the number of teams a candidate can create in a space
  public @Nonnull Team createTeam(
      @Nonnull Space space,
      boolean creatorPublishingConsent,
      boolean discoverable,
      @Nonnull SpaceMember creator) {
    if (space.isLocked()) {
      throw TeamException.ofCannotCreateTeamInLockedSpace();
    }
    if (creator.getRole() != SpaceRole.CANDIDATE) {
      throw TeamException.ofCreatorSpaceRoleForbidden(creator.getRole(), SpaceRole.CANDIDATE);
    }

    return TeamFactory.initializeTeam(space, creator)
        .creatorPublishingConsent(creatorPublishingConsent)
        .discoverable(discoverable)
        .build();
  }

  private void assertCanJoinTeamCondition(
      @Nonnull Team team, @Nonnull SpaceMember spaceMember, boolean publishingConsent) {
    if (spaceMember.getRole() != SpaceRole.CANDIDATE) {
      throw TeamException.ofCreatorSpaceRoleForbidden(SpaceRole.CANDIDATE, spaceMember.getRole());
    }
    team.canJoin(spaceMember, publishingConsent);
  }

  public void assertCanJoinTeam(
      @Nonnull Team team, @Nonnull SpaceMember spaceMember, boolean publishingConsent) {
    assertCanJoinTeamCondition(team, spaceMember, publishingConsent);
  }

  public TeamMember addCollaborator(
      @Nonnull Team team, @Nonnull SpaceMember spaceMember, boolean publishingConsent) {
    assertCanJoinTeamCondition(team, spaceMember, publishingConsent);
    return team.addCollaborator(spaceMember, publishingConsent);
  }
}
