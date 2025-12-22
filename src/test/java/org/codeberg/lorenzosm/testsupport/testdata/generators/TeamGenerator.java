/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators;

import jakarta.annotation.Nonnull;
import java.util.Set;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.services.TeamDomainService;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;

public final class TeamGenerator {

  private TeamGenerator() {}

  public static @Nonnull Team generateTeam(
      @Nonnull TeamDomainService teamDomainService,
      @Nonnull Space space,
      @Nonnull SpaceMember teamLeader,
      @Nonnull Set<SpaceMember> collaborators) {
    final Faker faker = FakerFactory.fromInstancio();
    final boolean leaderPublishingConsent = faker.bool().bool();
    final boolean discoverable = faker.bool().bool();
    final Team team =
        teamDomainService.createTeam(
            space, leaderPublishingConsent, discoverable, teamLeader);
    for (SpaceMember collaborator : collaborators) {
      team.addCollaborator(collaborator, faker.bool().bool());
    }
    return team;
  }
}
