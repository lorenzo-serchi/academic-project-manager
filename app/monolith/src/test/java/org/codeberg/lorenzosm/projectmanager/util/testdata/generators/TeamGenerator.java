/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.events.TeamEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.TeamDomainService;
import org.codeberg.lorenzosm.projectmanager.util.testdata.AppModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.BinomialPointProcess;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.InstantUtils;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.ModelGenerator;

@ApplicationScoped
public class TeamGenerator {

  // parameters
  private static final int TEAMS_CREATED_PER_CANDIDATE_AVG = 4;
  private static final double VERIFIED_TEAM_PROBABILITY = 0.8;

  // distributions
  private static final Function<Space, BinomialPointProcess> TEAM_CREATION_PROCESS =
      space ->
          BinomialPointProcess.fromAverage(
              space.getPreferences().getTeamMembershipsLimit(),
              TEAMS_CREATED_PER_CANDIDATE_AVG,
              AppModel.getDefaultTeamCreationRange());

  private final TeamDomainService teamDomainService;
  private final TeamEventPublisher teamEventPublisher;

  @Inject
  TeamGenerator(@Nonnull TeamDomainService teamDomainService, @Nonnull TeamEventPublisher teamEventPublisher) {
    this.teamDomainService = teamDomainService;
    this.teamEventPublisher = teamEventPublisher;
  }

  public @Nonnull Set<Team> generateTeams(
      @Nonnull SpaceMember candidate, @Nonnull TeamModel teamModel) {
    final Set<Team> teams =
        TEAM_CREATION_PROCESS
            .apply(candidate.getSpace())
            .mapInstants(createdAt -> generateTeam(candidate, teamModel, createdAt))
            .collect(Collectors.toSet());
    final Set<Team> teamsToVerify =
        teams.stream()
            .filter(team -> GenerationContext.sampleDefaultBernoulli(VERIFIED_TEAM_PROBABILITY))
            .collect(Collectors.toSet());
    for (Team teamToVerify : teamsToVerify) {
      teamDomainService.verifyTeam(
          teamToVerify, InstantUtils.randomBetween(AppModel.getDefaultTeamVerificationRange()));
    }
    return teams;
  }

  private @Nonnull Team generateTeam(
      @Nonnull SpaceMember candidate, @Nonnull TeamModel teamModel, @Nonnull Instant createdAt) {
    final ModelGenerator<TeamModel> modelGenerator = ModelGenerator.fromModel(teamModel);
    final Team team = teamDomainService.createTeam(
        modelGenerator.generateField(TeamModel::creatorPublishingConsent),
        modelGenerator.generateField(TeamModel::discoverable),
        candidate,
        createdAt);
    teamEventPublisher.publish(team.extractDomainEvents());
    return team;
  }
}
