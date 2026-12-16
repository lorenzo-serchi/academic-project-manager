/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamOfTheTeamMemberIs;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Comparator;
import org.codeberg.lorenzosm.projectmanager.common.application.util.TransactionUtils;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.command.TeamMemberUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.services.SpaceMemberService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember.TeamMemberLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberRepository;
import org.codeberg.lorenzosm.projectmanager.util.ApplicationServiceIT;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamMemberModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.TeamSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultTeamMemberServiceIT extends ApplicationServiceIT {

  @Inject TransactionUtils txUtils;
  @Inject TeamSeeder teamSeeder;
  @Inject TeamMemberRepository teamMemberRepository;
  @Inject SpaceMemberService spaceMemberService;

  // SUT
  @Inject DefaultTeamMemberService teamMemberService;

  @Test
  void successfully_consents_to_publishing_for_a_team_member() {
    // Given
    // a team where all members do not give publishing consent
    final Team team =
        teamSeeder.createTeamWithCollaborators(
            TeamModel.ofDefault(), TeamMemberModel.ofNotConsenting());

    // one of its members
    final TeamMember teamMember =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                txUtils
                    .runInNewTransaction(
                        () -> teamMemberRepository.loadAll(teamOfTheTeamMemberIs(team)))
                    .stream()
                    .sorted(Comparator.comparing(TeamMember::getIdNonNull))
                    .toArray(TeamMember[]::new));

    // a command that consents to publishing for the team member
    final TeamMemberUpdateCommand updateCmd =
        TeamMemberUpdateCommand.newBuilder(teamMember.getTeamMemberId())
            .publishingConsent(true)
            .build();

    // When
    teamMemberService.updateTeamMember(updateCmd, TeamMemberFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> teamMemberRepository.loadById(teamMember.getTeamMemberId())))
        .hasValueSatisfying(
            updatedTeamMember -> assertThat(updatedTeamMember.getPublishingConsent()).isTrue());
  }

  @Test
  void consents_to_publishing_for_a_team_member_only_if_they_have_not_left_the_space() {
    // Given
    // a team where all members do not give publishing consent
    final Team team =
        teamSeeder.createTeamWithCollaborators(
            TeamModel.ofDefault(), TeamMemberModel.ofNotConsenting());

    // one of its members
    final TeamMember teamMember =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                txUtils
                    .runInNewTransaction(() ->
                        teamMemberRepository.loadAll(
                            teamOfTheTeamMemberIs(team),
                            Loading.with(TeamMemberLoadableField.SPACE_MEMBER).build()))
                    .stream()
                    .sorted(Comparator.comparing(TeamMember::getIdNonNull))
                    .toArray(TeamMember[]::new));

    // the member leaves the space
    spaceMemberService.leaveSpace(teamMember.asSpaceMember().getSpaceMemberId());

    // a command that consents to publishing for the team member
    final TeamMemberUpdateCommand updateCmd =
        TeamMemberUpdateCommand.newBuilder(teamMember.getTeamMemberId())
            .publishingConsent(true)
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> teamMemberService.updateTeamMember(updateCmd, TeamMemberFetchOptions.ofDefault()))
        .isInstanceOf(TeamMemberException.class);
  }

  @Test
  void successfully_withdraws_publishing_consent_for_a_team_member() {
    // Given
    // a team where all members give publishing consent
    final Team team =
        teamSeeder.createTeamWithCollaborators(
            TeamModel.ofDefault(), TeamMemberModel.ofConsenting());

    // one of its members
    final TeamMember teamMember =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                txUtils
                    .runInNewTransaction(
                        () -> teamMemberRepository.loadAll(teamOfTheTeamMemberIs(team)))
                    .stream()
                    .sorted(Comparator.comparing(TeamMember::getIdNonNull))
                    .toArray(TeamMember[]::new));

    // a command that withdraws publishing consent for the team member
    final TeamMemberUpdateCommand updateCmd =
        TeamMemberUpdateCommand.newBuilder(teamMember.getTeamMemberId())
            .publishingConsent(false)
            .build();

    // When
    teamMemberService.updateTeamMember(updateCmd, TeamMemberFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> teamMemberRepository.loadById(teamMember.getTeamMemberId())))
        .hasValueSatisfying(
            updatedTeamMember -> assertThat(updatedTeamMember.getPublishingConsent()).isFalse());
  }

  @Test
  void withdraws_publishing_consent_for_a_team_member_only_if_they_have_not_left_the_space() {
    // Given
    // a team where all members give publishing consent
    final Team team =
        teamSeeder.createTeamWithCollaborators(
            TeamModel.ofDefault(), TeamMemberModel.ofConsenting());

    // one of its members
    final TeamMember teamMember =
        GenerationContext.ofDefault()
            .faker()
            .options()
            .option(
                txUtils
                    .runInNewTransaction(() ->
                        teamMemberRepository.loadAll(
                            teamOfTheTeamMemberIs(team),
                            Loading.with(TeamMemberLoadableField.SPACE_MEMBER).build()))
                    .stream()
                    .sorted(Comparator.comparing(TeamMember::getIdNonNull))
                    .toArray(TeamMember[]::new));

    // the member leaves the space
    spaceMemberService.leaveSpace(teamMember.asSpaceMember().getSpaceMemberId());

    // a command that withdraws publishing consent for the team member
    final TeamMemberUpdateCommand updateCmd =
        TeamMemberUpdateCommand.newBuilder(teamMember.getTeamMemberId())
            .publishingConsent(false)
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> teamMemberService.updateTeamMember(updateCmd, TeamMemberFetchOptions.ofDefault()))
        .isInstanceOf(TeamMemberException.class);
  }
}
