/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.util.testdata.AppModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.TeamGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceMemberModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamMemberModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional
public class TeamSeeder {

  private static final int DEFAULT_TEAM_MEMBERS_COUNT = Team.MAX_TEAM_MEMBERS / 2;
  private static final int DEFAULT_TEAM_COLLABORATORS_COUNT = DEFAULT_TEAM_MEMBERS_COUNT - 1;

  private final TeamGenerator teamGenerator;
  private final SpaceSeeder spaceSeeder;
  private final SpaceMemberSeeder spaceMemberSeeder;

  @Inject
  TeamSeeder(
      @Nonnull TeamGenerator teamGenerator,
      @Nonnull SpaceSeeder spaceSeeder,
      @Nonnull SpaceMemberSeeder spaceMemberSeeder) {
    this.teamGenerator = teamGenerator;
    this.spaceSeeder = spaceSeeder;
    this.spaceMemberSeeder = spaceMemberSeeder;
  }

  public @Nonnull Team createTeamWithCollaborators(
      @Nonnull TeamModel teamModel, @Nonnull TeamMemberModel teamMemberModel) {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    final SpaceMember teamLeader =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());
    return doCreateTeamWithCollaborators(
        teamLeader, teamModel, teamMemberModel, DEFAULT_TEAM_COLLABORATORS_COUNT);
  }

  public @Nonnull Team createTeamWithCollaborators(
      @Nonnull Space space,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel,
      int collaboratorsCount) {
    final SpaceMember teamLeader =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());
    return doCreateTeamWithCollaborators(
        teamLeader, teamModel, teamMemberModel, collaboratorsCount);
  }

  public @Nonnull Team createTeamWithCollaborators(
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel,
      int collaboratorsCount) {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    final SpaceMember teamLeader =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());
    return doCreateTeamWithCollaborators(
        teamLeader, teamModel, teamMemberModel, collaboratorsCount);
  }

  public @Nonnull Team createTeam(@Nonnull TeamModel teamModel) {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    final SpaceMember teamLeader =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());
    return teamGenerator.generateTeam(
        teamLeader,
        emptySet(),
        teamModel,
        TeamMemberModel.ofDefault(),
        AppModel.getDefaultTeamCreationRange());
  }

  public @Nonnull Team createTeam(@Nonnull Space space, @Nonnull TeamModel teamModel) {
    final SpaceMember teamLeader =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());
    return teamGenerator.generateTeam(
        teamLeader,
        emptySet(),
        teamModel,
        TeamMemberModel.ofDefault(),
        AppModel.getDefaultTeamCreationRange());
  }

  public @Nonnull Team createTeam(
      @Nonnull SpaceMember teamLeader,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel) {
    return teamGenerator.generateTeam(
        teamLeader, emptySet(), teamModel, teamMemberModel, AppModel.getDefaultTeamCreationRange());
  }

  public @Nonnull Team createTeamWithCollaborators(
      @Nonnull SpaceMember teamLeader,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel) {
    return doCreateTeamWithCollaborators(
        teamLeader, teamModel, teamMemberModel, DEFAULT_TEAM_COLLABORATORS_COUNT);
  }

  public @Nonnull Set<Team> createTeamsFromLeaders(
      @Nonnull Set<SpaceMember> teamLeaders, @Nonnull TeamModel teamModel) {
    return teamLeaders.stream()
        .map(teamLeader ->
            teamGenerator.generateTeam(
                teamLeader,
                emptySet(),
                teamModel,
                TeamMemberModel.ofDefault(),
                AppModel.getDefaultTeamCreationRange()))
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<Team> createTeamsFromCandidates(@Nonnull Set<SpaceMember> candidates) {
    return teamGenerator.generateTeamsFromCandidates(
        candidates, TeamModel.ofDefault(), TeamMemberModel.ofDefault());
  }

  public @Nonnull Team createTeam(
      @Nonnull Space space,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel,
      @Nonnull TimeRange timeRange) {
    final SpaceMember teamLeader =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());
    return teamGenerator.generateTeam(
        teamLeader, emptySet(), teamModel, teamMemberModel, timeRange);
  }

  public @Nonnull Set<Team> createTeams(
      @Nonnull Space space,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel,
      int count) {
    final Set<Team> teams = new HashSet<>();
    for (int i = 0; i < count; i++) {
      final SpaceMember teamLeader =
          spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());
      teams.add(
          teamGenerator.generateTeam(
              teamLeader,
              emptySet(),
              teamModel,
              teamMemberModel,
              AppModel.getDefaultTeamCreationRange()));
    }
    return teams;
  }

  private @Nonnull Team doCreateTeamWithCollaborators(
      @Nonnull SpaceMember teamLeader,
      @Nonnull TeamModel teamModel,
      @Nonnull TeamMemberModel teamMemberModel,
      int collaboratorsCount) {
    final Set<SpaceMember> teamCollaborators =
        spaceMemberSeeder.createSpaceMembers(
            teamLeader.getSpace(), SpaceMemberModel.ofCandidate(), collaboratorsCount);
    return teamGenerator.generateTeam(
        teamLeader,
        teamCollaborators,
        teamModel,
        teamMemberModel,
        AppModel.getDefaultTeamCreationRange());
  }
}
