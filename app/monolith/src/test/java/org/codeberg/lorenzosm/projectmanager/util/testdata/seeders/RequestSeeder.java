/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.RequestGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.RequestModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceMemberModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional
public class RequestSeeder {

  private final TeamSeeder teamSeeder;
  private final SpaceMemberSeeder spaceMemberSeeder;
  private final RequestGenerator requestGenerator;

  @Inject
  public RequestSeeder(
      @Nonnull TeamSeeder teamSeeder,
      @Nonnull SpaceMemberSeeder spaceMemberSeeder,
      @Nonnull RequestGenerator requestGenerator) {
    this.teamSeeder = teamSeeder;
    this.spaceMemberSeeder = spaceMemberSeeder;
    this.requestGenerator = requestGenerator;
  }

  public @Nonnull TeamJoinRequest createTeamJoinRequest(
      @Nonnull Team team, @Nonnull RequestModel requestModel) {
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(team.getSpace(), SpaceMemberModel.ofCandidate());
    return requestGenerator.generateTeamJoinRequest(
        team,
        candidate,
        requestModel,
        TimeRange.ofAfterOrAt(team.getCreatedAt(), candidate.getJoinedAt()));
  }
}
