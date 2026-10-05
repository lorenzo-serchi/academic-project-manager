/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.util.HashSet;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.TeamGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamModel;

@ApplicationScoped
@Transactional(TxType.REQUIRES_NEW)
public class TeamSeeder {

  private final TeamGenerator teamGenerator;

  @Inject
  TeamSeeder(@Nonnull TeamGenerator teamGenerator) {
    this.teamGenerator = teamGenerator;
  }

  public @Nonnull Set<Team> createTeams(@Nonnull Set<SpaceMember> candidates) {
    final Set<Team> teams = new HashSet<>();
    for (SpaceMember candidate : candidates) {
      teams.addAll(teamGenerator.generateTeams(candidate, TeamModel.ofDefault()));
    }
    return teams;
  }
}
