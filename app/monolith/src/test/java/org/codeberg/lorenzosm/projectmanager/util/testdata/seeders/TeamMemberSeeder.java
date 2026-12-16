/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.TeamMemberGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceMemberModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamMemberModel;

@ApplicationScoped
@Transactional
public class TeamMemberSeeder {

  private final SpaceMemberSeeder spaceMemberSeeder;
  private final TeamMemberGenerator teamMemberGenerator;

  @Inject
  public TeamMemberSeeder(
      @Nonnull SpaceMemberSeeder spaceMemberSeeder,
      @Nonnull TeamMemberGenerator teamMemberGenerator) {
    this.spaceMemberSeeder = spaceMemberSeeder;
    this.teamMemberGenerator = teamMemberGenerator;
  }

  public @Nonnull Set<TeamMember> createTeamMembers(
      @Nonnull Team team, @Nonnull TeamMemberModel teamMemberModel, int count) {
    return spaceMemberSeeder
        .createSpaceMembers(team.getSpace(), SpaceMemberModel.ofCandidate(), count)
        .stream()
        .map(candidate -> teamMemberGenerator.generateTeamMember(team, candidate, teamMemberModel))
        .collect(Collectors.toSet());
  }
}
