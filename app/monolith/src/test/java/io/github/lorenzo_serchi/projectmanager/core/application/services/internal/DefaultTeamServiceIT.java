/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceMemberService;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException.SpaceError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team.TeamLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException.TeamError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamRepository;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.TeamGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TeamSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultTeamServiceIT extends ApplicationServiceIT {

  // TODO [test] write test that checks space member status is changed on increase of team
  // memberships...
  // TODO [test] write test that checks space member team memberships count is aligned with team
  // memberships

  private static final int SPACE_MAX_TEAMS = 200;

  @Inject TransactionUtils txUtils;
  @Inject SpaceSeeder spaceSeeder;
  @Inject SpaceService spaceService;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject SpaceMemberService spaceMemberService;
  @Inject TeamSeeder teamSeeder;
  @Inject TeamGenerator teamGenerator;
  @Inject TeamRepository teamRepository;

  // SUT
  @Inject DefaultTeamService teamService;

  @Test
  void successfully_creates_a_team() {
    // Given
    // an unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // a candidate in the space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());

    // a valid team creation command
    final TeamCreationCommand teamCreationCmd =
        teamGenerator
            .generateTeamCreationCommand(
                space, candidate, TeamModel.ofDefault(), TeamMemberModel.ofDefault())
            .build();

    // When
    final TeamDto createdTeam =
        teamService.createTeam(teamCreationCmd, TeamFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                teamRepository.loadById(
                    TeamIdExt.of(createdTeam.id()),
                    Loading.with(TeamLoadableField.SPACE)
                        .andWith(TeamLoadableField.LEADER)
                        .build())))
        .hasValueSatisfying(team -> {
          assertThat(team.getSpace().getSpaceId()).isEqualTo(teamCreationCmd.spaceId());
          assertThat(team.isDiscoverable()).isEqualTo(teamCreationCmd.discoverable());
          assertThat(team.getLeader().getPublishingConsent())
              .isEqualTo(teamCreationCmd.creatorPublishingConsent());
          assertThat(team.getLeaderUserId()).isEqualTo(teamCreationCmd.creatorUserId());
        });
  }

  @Test
  void creates_a_team_only_if_the_space_is_unlocked() {
    // Given
    // an unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // a candidate in the space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());

    // lock the space
    spaceService.updateSpace(
        SpaceUpdateCommand.newBuilder(space.getSpaceId()).locked(true).build(),
        SpaceFetchOptions.ofDefault());

    // a valid team creation command
    final TeamCreationCommand teamCreationCmd =
        teamGenerator
            .generateTeamCreationCommand(
                space, candidate, TeamModel.ofDefault(), TeamMemberModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(() -> teamService.createTeam(teamCreationCmd, TeamFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TeamException.class,
            e -> assertThat(e.domainError()).isEqualTo(TeamError.NOT_CREATABLE_IN_LOCKED_SPACE));
  }

  @Test
  void creates_a_team_only_if_the_space_has_not_reached_its_maximum_allowed_teams() {
    // Given
    // an unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // SPACE_MAX_TEAMS + 1 candidates in the space
    final Set<SpaceMember> candidates =
        spaceMemberSeeder.createSpaceMembers(
            space, SpaceMemberModel.ofCandidate(), SPACE_MAX_TEAMS);
    final SpaceMember teamLeader =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());

    // SPACE_MAX_TEAMS in the space
    for (SpaceMember candidate : candidates) {
      teamSeeder.createTeam(candidate, TeamModel.ofDefault(), TeamMemberModel.ofDefault());
    }

    // a valid team creation command
    final TeamCreationCommand teamCreationCmd =
        teamGenerator
            .generateTeamCreationCommand(
                space, teamLeader, TeamModel.ofDefault(), TeamMemberModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(() -> teamService.createTeam(teamCreationCmd, TeamFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceException.class,
            e -> assertThat(e.domainError()).isEqualTo(SpaceError.TEAMS_LIMIT_REACHED));
  }

  @Test
  void creates_a_team_only_if_the_candidate_has_not_left_the_space() {
    // Given
    // an unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // a candidate in the space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());

    // the candidate leaves the space
    spaceMemberService.leaveSpace(candidate.getSpaceMemberId());

    // a valid team creation command
    final TeamCreationCommand teamCreationCmd =
        teamGenerator
            .generateTeamCreationCommand(
                space, candidate, TeamModel.ofDefault(), TeamMemberModel.ofDefault())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() -> teamService.createTeam(teamCreationCmd, TeamFetchOptions.ofDefault()))
        .isInstanceOf(TeamException.class);
  }

  @Test
  void successfully_verifies_a_team() {
    // Given
    // an unverified team
    final Team team = teamSeeder.createTeam(TeamModel.ofUnverified());

    // a valid command that verifies the team
    final TeamUpdateCommand updateCmd =
        TeamUpdateCommand.newBuilder(team.getTeamId()).verified(true).build();

    // When
    teamService.updateTeam(updateCmd, TeamFetchOptions.ofDefault());

    // Then
    assertThat(txUtils.runInNewTransaction(() -> teamRepository.loadById(team.getTeamId())))
        .hasValueSatisfying(updatedTeam -> {
          assertThat(updatedTeam.isVerified()).isTrue();
          assertThat(updatedTeam.getVerifiedAt()).isEqualTo(FakeInstant.NOW);
        });
  }

  @Test
  void successfully_hides_a_team() {
    // Given
    // a discoverable team
    final Team team = teamSeeder.createTeam(TeamModel.ofDiscoverable());

    // a valid command that hides the team
    final TeamUpdateCommand updateCmd =
        TeamUpdateCommand.newBuilder(team.getTeamId()).discoverable(false).build();

    // When
    teamService.updateTeam(updateCmd, TeamFetchOptions.ofDefault());

    // Then
    assertThat(txUtils.runInNewTransaction(() -> teamRepository.loadById(team.getTeamId())))
        .hasValueSatisfying(updatedTeam -> assertThat(updatedTeam.isDiscoverable()).isFalse());
  }

  @Test
  void hides_a_team_only_if_the_leader_has_not_left_the_space() {
    // Given
    // a discoverable team
    final Team team = teamSeeder.createTeam(TeamModel.ofDiscoverable());

    // the team leader leaves the space
    spaceMemberService.leaveSpace(team.getLeader().asSpaceMember().getSpaceMemberId());

    // a valid command that hides the team
    final TeamUpdateCommand updateCmd =
        TeamUpdateCommand.newBuilder(team.getTeamId()).discoverable(false).build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() -> teamService.updateTeam(updateCmd, TeamFetchOptions.ofDefault()))
        .isInstanceOf(TeamException.class);
  }

  @Test
  void successfully_makes_a_team_discoverable() {
    // Given
    // a hidden team
    final Team team = teamSeeder.createTeam(TeamModel.ofHidden());

    // a valid command that makes the team discoverable
    final TeamUpdateCommand updateCmd =
        TeamUpdateCommand.newBuilder(team.getTeamId()).discoverable(true).build();

    // When
    teamService.updateTeam(updateCmd, TeamFetchOptions.ofDefault());

    // Then
    assertThat(txUtils.runInNewTransaction(() -> teamRepository.loadById(team.getTeamId())))
        .hasValueSatisfying(updatedTeam -> assertThat(updatedTeam.isDiscoverable()).isTrue());
  }

  @Test
  void makes_a_team_discoverable_only_if_the_leader_has_not_left_the_space() {
    // Given
    // a hidden team
    final Team team = teamSeeder.createTeam(TeamModel.ofHidden());

    // the team leader leave the space
    spaceMemberService.leaveSpace(team.getLeader().asSpaceMember().getSpaceMemberId());

    // a valid command that makes the team discoverable
    final TeamUpdateCommand updateCmd =
        TeamUpdateCommand.newBuilder(team.getTeamId()).discoverable(true).build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() -> teamService.updateTeam(updateCmd, TeamFetchOptions.ofDefault()))
        .isInstanceOf(TeamException.class);
  }
}
