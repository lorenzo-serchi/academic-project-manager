/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.not;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamOfTheTeamMemberIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberSpecification.userIsTeamLeader;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import java.util.Comparator;
import org.codeberg.lorenzosm.projectmanager.common.application.util.TransactionUtils;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import org.codeberg.lorenzosm.projectmanager.common.util.MathUtil;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.creation.TaskAssignmentRequestCreationCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.creation.TeamJoinRequestCreationCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.command.review.TeamJoinRequestReviewCmd;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.in.query.RequestFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.services.SpaceMemberService;
import org.codeberg.lorenzosm.projectmanager.core.application.services.TeamService;
import org.codeberg.lorenzosm.projectmanager.core.application.services.internal.request.DefaultRequestService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestStatus;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.RequestType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpacePreferences;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamException.TeamError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember.TeamMemberLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberException.TeamMemberError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberRepository;
import org.codeberg.lorenzosm.projectmanager.util.ApplicationServiceIT;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.RequestGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.RequestModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceMemberModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TaskModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamMemberModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.TeamModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.RequestSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.SpaceSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.TaskSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.TeamMemberSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.TeamSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.FakeInstant;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultRequestServiceIT extends ApplicationServiceIT {

  @Inject TransactionUtils txUtils;
  @Inject SpaceSeeder spaceSeeder;
  @Inject TaskSeeder taskSeeder;
  @Inject TeamSeeder teamSeeder;
  @Inject TeamService teamService;
  @Inject TeamMemberRepository teamMemberRepository;
  @Inject SpaceMemberService spaceMemberService;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject RequestSeeder requestseeder;
  @Inject RequestGenerator requestGenerator;
  @Inject RequestRepository requestRepository;
  @Inject TeamMemberSeeder teamMemberSeeder;

  // SUT
  @Inject DefaultRequestService requestService;

  @Test
  void successfully_creates_a_team_join_request() {
    // Given
    // a discoverable and unverified team
    final Team team =
        teamSeeder.createTeam(TeamModel.newBuilder().discoverable(true).verified(false).build());

    // a candidate in the same space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(team.getSpace(), SpaceMemberModel.ofCandidate());

    // a valid 'team join request' creation command
    final TeamJoinRequestCreationCmd creationCmd =
        requestGenerator
            .generateTeamJoinRequestCreationCmd(team, candidate, RequestModel.ofPending())
            .build();

    // When
    final RequestDto createdRequest =
        requestService.createRequest(creationCmd, RequestFetchOptions.ofDefault());

    // Then
    txUtils.runInNewTransaction(() ->
        assertThat(requestRepository.loadById(RequestIdExt.of(createdRequest.id())))
            .hasValueSatisfying(request -> {
              // generic request fields
              assertThat(request.getSpace().getSpaceId()).isEqualTo(team.getSpace().getSpaceId());
              assertThat(request.getType()).isEqualTo(RequestType.TEAM_JOIN);
              assertThat(request.getMessage()).isEqualTo(creationCmd.message());
              assertThat(request.getCreatedAt()).isEqualTo(FakeInstant.NOW);
              // specific fields to team join requests
              final TeamJoinRequest teamJoinRequest = (TeamJoinRequest) request;
              assertThat(teamJoinRequest.getTeam()).isEqualTo(team);
              assertThat(teamJoinRequest.getPublishingConsent())
                  .isEqualTo(creationCmd.publishingConsent());
            }));
  }

  @Test
  void
      creates_a_team_join_request_only_if_the_candidate_is_not_already_a_collaborator_of_the_team() {
    // Given
    // a space
    final Space space =
        spaceSeeder.createSpace(
            SpaceModel.newJoinableSpace()
                .preferences(
                    SpacePreferences.newBuilder()
                        .teamMembershipsLimit(MathUtil.toByteExact(Team.MAX_TEAM_MEMBERS))
                        .build())
                .build());

    // a discoverable and unverified team
    final Team team =
        teamSeeder.createTeamWithCollaborators(
            space,
            TeamModel.newBuilder().discoverable(true).verified(false).build(),
            TeamMemberModel.ofDefault(),
            Team.MAX_TEAM_MEMBERS / 2);

    // one of its collaborators
    final SpaceMember teamCollaborator =
        txUtils
            .runInNewTransaction(() ->
                GenerationContext.ofDefault()
                    .faker()
                    .options()
                    .option(
                        teamMemberRepository
                            .loadAll(
                                teamOfTheTeamMemberIs(team).and(not(userIsTeamLeader())),
                                Loading.with(TeamMemberLoadableField.SPACE_MEMBER).build())
                            .stream()
                            .sorted(Comparator.comparing(TeamMember::getIdNonNull))
                            .toArray(TeamMember[]::new)))
            .asSpaceMember();

    // a valid 'team join request' creation command
    final TeamJoinRequestCreationCmd creationCmd =
        requestGenerator
            .generateTeamJoinRequestCreationCmd(team, teamCollaborator, RequestModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(
            () -> requestService.createRequest(creationCmd, RequestFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TeamMemberException.class,
            e -> assertThat(e.domainError()).isEqualTo(TeamMemberError.EXISTS));
  }

  @Test
  void creates_a_team_join_request_only_if_the_candidate_has_not_left_the_space() {
    // Given
    // a discoverable and unverified team
    final Team team =
        teamSeeder.createTeamWithCollaborators(
            TeamModel.newBuilder().discoverable(true).verified(false).build(),
            TeamMemberModel.ofDefault());

    // a candidate that has left the space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(team.getSpace(), SpaceMemberModel.ofCandidate());
    spaceMemberService.leaveSpace(candidate.getSpaceMemberId());

    // a valid 'team join request' creation command
    final TeamJoinRequestCreationCmd creationCmd =
        requestGenerator
            .generateTeamJoinRequestCreationCmd(team, candidate, RequestModel.ofDefault())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> requestService.createRequest(creationCmd, RequestFetchOptions.ofDefault()))
        .isInstanceOf(TeamMemberException.class);
  }

  @Test
  void creates_a_team_join_request_only_if_the_team_has_not_reached_its_maximum_allowed_members() {
    // Given
    // a full team
    final Team team =
        teamSeeder.createTeamWithCollaborators(
            TeamModel.ofUnverified(), TeamMemberModel.ofDefault(), Team.MAX_TEAM_MEMBERS - 1);

    // a candidate in the same space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(team.getSpace(), SpaceMemberModel.ofCandidate());

    // a valid 'team join request' creation command
    final TeamJoinRequestCreationCmd creationCmd =
        requestGenerator
            .generateTeamJoinRequestCreationCmd(team, candidate, RequestModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(
            () -> requestService.createRequest(creationCmd, RequestFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TeamException.class,
            e -> assertThat(e.domainError()).isEqualTo(TeamError.MEMBERS_LIMIT_REACHED));
  }

  @Test
  void creates_a_team_join_request_only_if_the_team_is_discoverable() {
    // Given
    // an unverified but hidden team
    final Team team =
        teamSeeder.createTeam(TeamModel.newBuilder().discoverable(false).verified(false).build());

    // a candidate in the same space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(team.getSpace(), SpaceMemberModel.ofCandidate());

    // a valid 'team join request' creation command
    final TeamJoinRequestCreationCmd creationCmd =
        requestGenerator
            .generateTeamJoinRequestCreationCmd(team, candidate, RequestModel.ofDefault())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> requestService.createRequest(creationCmd, RequestFetchOptions.ofDefault()))
        .isInstanceOf(TeamMemberException.class);
  }

  @Test
  void creates_a_team_join_request_only_if_the_team_is_unverified() {
    // Given
    //  discoverable but verified team
    final Team team =
        teamSeeder.createTeam(TeamModel.newBuilder().discoverable(true).verified(true).build());

    // a candidate in the same space
    final SpaceMember candidate =
        spaceMemberSeeder.createSpaceMember(team.getSpace(), SpaceMemberModel.ofCandidate());

    // a valid 'team join request' creation command
    final TeamJoinRequestCreationCmd creationCmd =
        requestGenerator
            .generateTeamJoinRequestCreationCmd(team, candidate, RequestModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(
            () -> requestService.createRequest(creationCmd, RequestFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            TeamMemberException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(TeamMemberError.NOT_CREATABLE_IN_VERIFIED_TEAM));
  }

  @Test
  void successfully_reviews_a_team_join_request() {
    // Given
    // a team
    final Team team = teamSeeder.createTeam(TeamModel.ofJoinable());

    // a pending team join request
    final TeamJoinRequest teamJoinRequest =
        requestseeder.createTeamJoinRequest(team, RequestModel.ofPending());

    // a valid command that reviews the team join request
    final TeamJoinRequestReviewCmd reviewCmd =
        requestGenerator
            .generateTeamJoinRequestReviewCmd(
                teamJoinRequest, team.getLeader().asSpaceMember(), RequestModel.ofDefault())
            .build();

    // When
    requestService.reviewRequest(reviewCmd, RequestFetchOptions.ofDefault());

    // Then
    txUtils.runInNewTransaction(() ->
        assertThat(requestRepository.loadById(teamJoinRequest.getRequestId()))
            .hasValueSatisfying(reviewedRequest -> {
              assertThat(reviewedRequest.getStatus().isReviewed()).isTrue();
              assertThat(reviewedRequest.getReviewedAt()).isEqualTo(FakeInstant.NOW);
              assertThat(reviewedRequest.getReviewer()).isEqualTo(team.getLeader().asSpaceMember());
              if (reviewCmd.accepted()) {
                assertThat(reviewedRequest.getStatus()).isEqualTo(RequestStatus.ACCEPTED);
                assertThat(reviewedRequest.getReasonOfDenial()).isNull();
              } else {
                assertThat(reviewedRequest.getStatus()).isEqualTo(RequestStatus.DENIED);
                assertThat(reviewedRequest.getReasonOfDenial())
                    .isEqualTo(reviewCmd.reasonOfDenial());
              }
            }));
  }

  @Test
  void
      cancels_a_team_join_request_and_returns_an_error_if_the_request_is_accepted_but_the_team_is_now_verified() {
    // Given
    // a team
    final Team team = teamSeeder.createTeam(TeamModel.ofJoinable());

    // a pending team join request
    final TeamJoinRequest teamJoinRequest =
        requestseeder.createTeamJoinRequest(team, RequestModel.ofPending());

    // verify the team
    teamService.updateTeam(
        TeamUpdateCommand.newBuilder(team.getTeamId()).verified(true).build(),
        TeamFetchOptions.ofDefault());

    // a valid command that accepts the team join request
    final TeamJoinRequestReviewCmd reviewCmd =
        requestGenerator
            .generateTeamJoinRequestReviewCmd(
                teamJoinRequest, team.getLeader().asSpaceMember(), RequestModel.ofAccepted())
            .build();

    // Then
    assertThatRequestIsCanceled(reviewCmd);
  }

  @Test
  void
      cancels_a_team_join_request_and_returns_an_error_if_the_request_is_accepted_but_the_team_is_now_full() {
    // Given
    // a team
    final Team team = teamSeeder.createTeam(TeamModel.ofJoinable());

    // a pending team join request
    final TeamJoinRequest teamJoinRequest =
        requestseeder.createTeamJoinRequest(team, RequestModel.ofPending());

    // fill the team up
    teamMemberSeeder.createTeamMembers(
        team, TeamMemberModel.ofDefault(), Team.MAX_TEAM_MEMBERS - team.getMembersCount());

    // a valid command that accepts the team join request
    final TeamJoinRequestReviewCmd reviewCmd =
        requestGenerator
            .generateTeamJoinRequestReviewCmd(
                teamJoinRequest, team.getLeader().asSpaceMember(), RequestModel.ofAccepted())
            .build();

    // Then
    assertThatRequestIsCanceled(reviewCmd);
  }

  @Test
  void successfully_creates_a_task_assignment_request_for_a_task_created_by_the_organizer() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // an undrafted task created by the organizer
    final Task task = taskSeeder.createTask(space.getOrganizer(), TaskModel.ofNotDrafted());

    // an unassigned and verified team
    final Team team = teamSeeder.createTeam(space, TeamModel.ofVerified());

    // ... and its leader
    final SpaceMember teamLeader = team.getLeader().asSpaceMember();

    // a valid 'task assignment request' creation command
    final TaskAssignmentRequestCreationCmd creationCmd =
        requestGenerator
            .generateTaskAssignmentRequestCreationCmd(
                task, team, teamLeader, RequestModel.ofPending())
            .build();

    // When
    final RequestDto createdRequest =
        requestService.createRequest(creationCmd, RequestFetchOptions.ofDefault());

    // Then
    txUtils.runInNewTransaction(() ->
        assertThat(requestRepository.loadById(RequestIdExt.of(createdRequest.id())))
            .hasValueSatisfying(request -> {
              // generic request fields
              assertThat(request.getSpace().getSpaceId()).isEqualTo(team.getSpace().getSpaceId());
              assertThat(request.getType()).isEqualTo(RequestType.TASK_ASSIGNMENT);
              assertThat(request.getMessage()).isEqualTo(creationCmd.message());
              assertThat(request.getCreatedAt()).isEqualTo(FakeInstant.NOW);
              // specific fields to task assignment requests
              final TaskAssignmentRequest taskAssignmentRequest = (TaskAssignmentRequest) request;
              assertThat(taskAssignmentRequest.getTeam()).isEqualTo(team);
              assertThat(taskAssignmentRequest.getTeam()).isEqualTo(team);
              assertThat(taskAssignmentRequest.getAssignment()).isNull();
            }));
  }

  // TODO [test] write a test for a task proposal
  // TODO [test] write tests that violate each pre-condition for task assignment requests
  // TODO [test] write similar tests for assignment progress review/team verification requests

  private void assertThatRequestIsCanceled(@Nonnull RequestReviewCmd reviewCmd) {
    // TODO [test] check the exact Domain Error (once implemented)
    assertThatThrownBy(
            () -> requestService.reviewRequest(reviewCmd, RequestFetchOptions.ofDefault()))
        .isInstanceOf(RequestException.class);

    assertThat(txUtils.runInNewTransaction(() -> requestRepository.loadById(reviewCmd.requestId())))
        .hasValueSatisfying(
            request -> assertThat(request.getStatus()).isEqualTo(RequestStatus.CANCELED));
  }
}
