/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TeamJoinRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.RequestGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.RequestModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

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
