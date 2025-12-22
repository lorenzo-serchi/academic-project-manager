/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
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

  public @Nonnull Team createTeam(
      @Nonnull Space space,
      boolean creatorPublishingConsent,
      boolean discoverable,
      @Nonnull SpaceMember creator) {
    if (space.isLocked()) {
      throw TeamException.ofCannotCreateTeamInLockedSpace();
    }
    if (creator.getRole() != SpaceRole.CANDIDATE) {
      throw TeamException.ofForbiddenCreatorSpaceRole(creator.getRole(), SpaceRole.CANDIDATE);
    }

    return TeamFactory.initializeTeam(space, creator)
        .creatorPublishingConsent(creatorPublishingConsent)
        .discoverable(discoverable)
        .build();
  }

  public TeamMember addCollaborator(
      @Nonnull Team team, @Nonnull SpaceMember spaceMember, boolean publishingConsent) {
    if (spaceMember.getRole() != SpaceRole.CANDIDATE) {
      throw TeamException.ofForbiddenCreatorSpaceRole(spaceMember.getRole(), SpaceRole.CANDIDATE);
    }
    return team.addCollaborator(spaceMember, publishingConsent);
  }
}
