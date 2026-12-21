/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import static java.util.stream.Collectors.groupingBy;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TeamDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TeamMemberDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.BinomialPointProcess;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
public class TeamGenerator {

  // parameters
  private static final int TEAMS_CREATED_PER_LEADER_AVG = 4;
  private static final double VERIFIED_TEAM_PROBABILITY = 0.8;
  private static final double TEAM_LEADER_PROBABILITY = 0.2;

  /** Probability that a candidate that is not a team leader is a collaborator. */
  private static final double COLLABORATOR_PROBABILITY = 0.8;

  // distributions
  private static final Function<Space, BinomialPointProcess> TEAM_CREATION_PROCESS =
      space ->
          BinomialPointProcess.fromAverage(
              space.getPreferences().getTeamMembershipsLimit(),
              TEAMS_CREATED_PER_LEADER_AVG,
              AppModel.getDefaultTeamCreationRange());

  private final TeamDomainService teamDomainService;
  private final TeamMemberDomainService teamMemberDomainService;
  private final TeamEventPublisher teamEventPublisher;

  @Inject
  TeamGenerator(
      @Nonnull TeamDomainService teamDomainService,
      @Nonnull TeamMemberDomainService teamMemberDomainService,
      @Nonnull TeamEventPublisher teamEventPublisher) {
    this.teamDomainService = teamDomainService;
    this.teamMemberDomainService = teamMemberDomainService;
    this.teamEventPublisher = teamEventPublisher;
  }

  public @Nonnull TeamCreationCommand.Builder generateTeamCreationCommand(
      @Nonnull Space space,
      @Nonnull SpaceMember teamLeader,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamLeaderModel) {
    final ModelGenerator<TeamModel> teamModelGenerator = ModelGenerator.fromModel(teamModel);
    final ModelGenerator<TeamMemberModel> teamLeaderModelGenerator =
        ModelGenerator.fromModel(teamLeaderModel);
    return TeamCreationCommand.newBuilder()
        .spaceId(space.getSpaceId())
        .discoverable(teamModelGenerator.generateField(TeamModel::discoverable))
        .creatorPublishingConsent(
            teamLeaderModelGenerator.generateField(TeamMemberModel::leaderPublishingConsent))
        .creatorUserId(teamLeader.getUserId());
  }

  public @Nonnull Team generateTeam(
      @Nonnull SpaceMember teamLeader,
      @Nonnull Set<SpaceMember> teamCollaborators,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel,
      @Nonnull TimeRange timeRange) {
    final Instant createdAt = InstantUtils.randomBetween(timeRange);
    final Instant verifiedAt = InstantUtils.randomBetween(createdAt, timeRange.end());
    return doGenerateTeam(
        teamLeader, teamCollaborators, teamModel, teamMemberModel, createdAt, verifiedAt);
  }

  public @Nonnull Set<Team> generateTeamsFromCandidates(
      @Nonnull Set<SpaceMember> candidates,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel) {
    final Map<Space, Set<SpaceMember>> teamLeadersBySpace =
        candidates.stream()
            .collect(
                groupingBy(
                    SpaceMember::getSpace,
                    Collectors.filtering(
                        ignored ->
                            GenerationContext.ofDefault().sampleBernoulli(TEAM_LEADER_PROBABILITY),
                        Collectors.toSet())));
    final Map<Space, Set<SpaceMember>> collaboratorsBySpace =
        candidates.stream()
            .filter(candidate ->
                // only include candidates from spaces where there is at least a team leader...
                teamLeadersBySpace.containsKey(candidate.getSpace())
                    // ... excluding the team leaders themselves
                    && teamLeadersBySpace.get(candidate.getSpace()).contains(candidate)
                    // ... excluding some percentage of remaining candidates
                    && GenerationContext.ofDefault().sampleBernoulli(COLLABORATOR_PROBABILITY))
            // collect to a mutable set so that the following code can remove collaborators as they
            // join teams
            .collect(groupingBy(SpaceMember::getSpace, Collectors.toCollection(HashSet::new)));

    final Set<Team> teams = new HashSet<>();
    for (Space space : teamLeadersBySpace.keySet()) {
      for (SpaceMember teamLeader : teamLeadersBySpace.get(space)) {
        teams.addAll(
            TEAM_CREATION_PROCESS
                .apply(teamLeader.getSpace())
                .mapInstants(createdAt ->
                    doRandomlyGenerateTeam(
                        teamLeader,
                        collaboratorsBySpace.get(space),
                        teamModel,
                        teamMemberModel,
                        createdAt,
                        InstantUtils.randomBetween(
                            createdAt, AppModel.getDefaultTeamCreationRange().end())))
                .collect(Collectors.toSet()));
      }
    }
    return teams;
  }

  private @Nonnull Team doGenerateTeam(
      @Nonnull SpaceMember teamLeader,
      @Nonnull Set<SpaceMember> teamCollaborators,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel,
      @Nonnull Instant createdAt,
      @Nonnull Instant verifiedAt) {
    // generate a team
    final ModelGenerator<TeamModel> teamModelGenerator = ModelGenerator.fromModel(teamModel);
    final ModelGenerator<TeamMemberModel> teamMemberModelGenerator =
        ModelGenerator.fromModel(teamMemberModel);
    final Team team =
        teamDomainService.createTeam(
            teamMemberModelGenerator.generateField(TeamMemberModel::leaderPublishingConsent),
            teamModelGenerator.generateField(TeamModel::discoverable),
            teamLeader,
            createdAt);
    // add the team collaborators
    teamCollaborators.forEach(teamCollaborator ->
        teamMemberDomainService.addCollaborator(
            team,
            teamCollaborator,
            teamMemberModelGenerator.generateField(TeamMemberModel::collaboratorPublishingConsent),
            InstantUtils.randomBetween(
                team.getCreatedAt(), AppModel.getDefaultTeamCreationRange().end())));
    // potentially verify the team
    if (teamModelGenerator.generateField(TeamModel::verified)) {
      teamDomainService.verifyTeam(team, verifiedAt);
    }
    return team;
  }

  private @Nonnull Team doRandomlyGenerateTeam(
      @Nonnull SpaceMember teamLeader,
      @Nonnull Set<SpaceMember> availableCollaborators,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel,
      @Nonnull Instant createdAt,
      @Nonnull Instant verifiedAt) {
    // generate a team
    final ModelGenerator<TeamModel> teamModelGenerator = ModelGenerator.fromModel(teamModel);
    final ModelGenerator<TeamMemberModel> teamMemberModelGenerator =
        ModelGenerator.fromModel(teamMemberModel);
    final Team team =
        teamDomainService.createTeam(
            teamMemberModelGenerator.generateField(TeamMemberModel::leaderPublishingConsent),
            teamModelGenerator.generateField(TeamModel::discoverable),
            teamLeader,
            createdAt);
    // add some of the available collaborators
    availableCollaborators.stream()
        .filter(collaborator ->
            teamMemberDomainService.canJoinTeam(team, collaborator).isGranted()
                && GenerationContext.sampleDefaultBernoulli((double) 1 / team.getMembersCount()))
        .forEach(teamCollaborator ->
            teamMemberDomainService.addCollaborator(
                team,
                teamCollaborator,
                teamMemberModelGenerator.generateField(
                    TeamMemberModel::collaboratorPublishingConsent),
                InstantUtils.randomBetween(createdAt, verifiedAt)));
    // potentially verify it
    if (GenerationContext.sampleDefaultBernoulli(VERIFIED_TEAM_PROBABILITY)) {
      teamDomainService.verifyTeam(team, verifiedAt);
    }
    teamEventPublisher.publish(team.extractDomainEvents());
    return team;
  }
}
