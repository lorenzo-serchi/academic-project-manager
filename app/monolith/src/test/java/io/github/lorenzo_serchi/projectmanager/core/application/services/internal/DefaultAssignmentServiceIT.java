/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsAdvising;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIsAdvisorToAssignment;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberSpecification.teamOfTheTeamMemberIs;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.Comparator;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AdvisorAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AssignmentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException.AssignmentError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException.SpaceMemberError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberRepository;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AssignmentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TeamSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultAssignmentServiceIT extends ApplicationServiceIT {

  private static final int ASSIGNMENT_MAX_ADVISORS = 10;

  @Inject TransactionUtils txUtils;
  @Inject AssignmentSeeder assignmentSeeder;
  @Inject AssignmentRepository assignmentRepository;
  @Inject SpaceSeeder spaceSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject SpaceMemberRepository spaceMemberRepository;
  @Inject TeamSeeder teamSeeder;
  @Inject TeamMemberRepository teamMemberRepository;

  // SUT
  @Inject DefaultAssignmentService assignmentService;

  @Test
  void successfully_grades_an_active_assignment() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a valid command that sets the assignment's score
    final AssignmentUpdateCommand assignmentGradingCmd =
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .score(
                ModelGenerator.fromModel(AssignmentModel.ofDefault())
                    .generateField(AssignmentModel::score))
            .build();

    // When
    assignmentService.updateAssignment(assignmentGradingCmd, AssignmentFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> assignmentRepository.loadById(assignment.getAssignmentId())))
        .hasValueSatisfying(gradedAssignment -> {
          assertThat(gradedAssignment.getStatus()).isEqualTo(AssignmentStatus.ARCHIVED);
          assertThat(gradedAssignment.getScore()).isEqualTo(assignmentGradingCmd.score().get());
        });
  }

  @Test
  void successfully_changes_the_score_on_an_archived_assignment() {
    // Given
    // an archived assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofArchived());

    // a valid command that changes the assignment's score
    final AssignmentUpdateCommand assignmentGradingCmd =
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .score(
                ModelGenerator.fromModel(AssignmentModel.ofDefault())
                    .generateField(AssignmentModel::score))
            .build();

    // When
    assignmentService.updateAssignment(assignmentGradingCmd, AssignmentFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> assignmentRepository.loadById(assignment.getAssignmentId())))
        .hasValueSatisfying(gradedAssignment -> {
          assertThat(gradedAssignment.getScore()).isEqualTo(assignmentGradingCmd.score().get());
        });
  }

  @Test
  void successfully_publishes_an_archived_but_unpublished_assignment() {
    // Given
    // a verified team where all members have provided publishing consent
    final Team team =
        teamSeeder.createTeamWithCollaborators(
            TeamModel.ofVerified(), TeamMemberModel.ofConsenting());

    // an archived (but unpublished) assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(
            team, AssignmentModel.newBuilder().archived(true).published(false).build());

    // a valid command that publishes the assignment
    final AssignmentUpdateCommand assignmentGradingCmd =
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .status(AssignmentStatus.PUBLISHED)
            .build();

    // When
    assignmentService.updateAssignment(assignmentGradingCmd, AssignmentFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> assignmentRepository.loadById(assignment.getAssignmentId())))
        .hasValueSatisfying(gradedAssignment -> {
          assertThat(gradedAssignment.getStatus()).isEqualTo(AssignmentStatus.PUBLISHED);
        });
  }

  @Test
  void publishes_an_archived_assignment_only_if_all_team_members_have_provided_consent() {
    // Given
    // an archived assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofArchived());

    // where one team member has not provided publishing consent
    txUtils.runInNewTransaction(() ->
        teamMemberRepository.loadAll(teamOfTheTeamMemberIs(assignment.getTeam())).stream()
            .findAny()
            .orElseThrow()
            .witholdPublishingConsent(FakeInstant.NOW));

    // a valid command that publishes the assignment
    final AssignmentUpdateCommand publishingCmd =
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .status(AssignmentStatus.PUBLISHED)
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() ->
            assignmentService.updateAssignment(publishingCmd, AssignmentFetchOptions.ofDefault()))
        .isInstanceOf(AssignmentException.class);
  }

  @Test
  void successfully_unpublishes_a_published_assignment() {
    // Given
    // a published assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofPublished());

    // a valid command that unpublishes the assignment
    final AssignmentUpdateCommand unpublishingCmd =
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .status(AssignmentStatus.ARCHIVED)
            .build();

    // Then
    assertThatCode(() ->
            assignmentService.updateAssignment(unpublishingCmd, AssignmentFetchOptions.ofDefault()))
        .doesNotThrowAnyException();

    assertThat(
            txUtils.runInNewTransaction(
                () -> assignmentRepository.loadById(assignment.getAssignmentId())))
        .hasValueSatisfying(unpublishedAssignment -> {
          assertThat(unpublishedAssignment.getStatus())
              .isNotIn(AssignmentStatus.getPublishedStates());
        });
  }

  @Test
  void successfully_changes_the_progress_of_an_active_assignment() {
    // Given
    // an active assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofActive());

    // a valid command that changes the assignment's progress
    final AssignmentUpdateCommand progressUpdateCmd =
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .progress(
                ModelGenerator.fromModel(AssignmentModel.ofDefault())
                    .generateField(AssignmentModel::progress))
            .build();

    // When
    assignmentService.updateAssignment(progressUpdateCmd, AssignmentFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> assignmentRepository.loadById(assignment.getAssignmentId())))
        .hasValueSatisfying(updatedAssignment -> {
          assertThat(updatedAssignment.getProgress()).isEqualTo(progressUpdateCmd.progress().get());
        });
  }

  @Test
  void changes_the_progress_only_of_an_active_assignment() {
    // Given
    // an archived assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofArchived());

    // a valid command that changes the assignment's progress
    final AssignmentUpdateCommand progressUpdateCmd =
        AssignmentUpdateCommand.newBuilder(assignment.getAssignmentId())
            .progress(
                ModelGenerator.fromModel(AssignmentModel.ofDefault())
                    .generateField(AssignmentModel::progress))
            .build();

    // Then
    assertThatThrownBy(() ->
            assignmentService.updateAssignment(
                progressUpdateCmd, AssignmentFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            AssignmentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(AssignmentError.ARCHIVED_PROGRESS_NOT_CHANGEABLE));
  }

  @Test
  void successfully_adds_an_advisor_to_an_active_assignment() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // with an available advisor
    final SpaceMember advisor =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofAvailableAdvisor());

    // and an active assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // and a valid command that adds the advisor to the assignment
    final AdvisorAssignmentCommand advisorAssignmentCmd =
        new AdvisorAssignmentCommand(assignment.getAssignmentId(), advisor.getSpaceMemberId());

    // When
    assignmentService.addAdvisorToAssignment(advisorAssignmentCmd);

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                assignmentRepository.exists(
                    assignmentIs(assignment).and(userIsAdvising(advisor.getUserId())))))
        .isTrue();
  }

  @Test
  void adds_an_advisor_only_to_an_active_assignment() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // with an available advisor
    final SpaceMember advisor =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofAvailableAdvisor());

    // and an archived assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofArchived());

    // and a valid command that adds the advisor to the assignment
    final AdvisorAssignmentCommand advisorAssignmentCmd =
        new AdvisorAssignmentCommand(assignment.getAssignmentId(), advisor.getSpaceMemberId());

    // Then
    assertThatThrownBy(() -> assignmentService.addAdvisorToAssignment(advisorAssignmentCmd))
        .isInstanceOfSatisfying(
            AssignmentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(AssignmentError.ARCHIVED_ADVISORS_NOT_CHANGEABLE));
  }

  @Test
  void adds_an_advisor_only_if_they_are_available() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // with an advisor that is not available
    final SpaceMember advisor =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofUnAvailableAdvisor());

    // and an active assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // and a valid command that adds the advisor to the assignment
    final AdvisorAssignmentCommand advisorAssignmentCmd =
        new AdvisorAssignmentCommand(assignment.getAssignmentId(), advisor.getSpaceMemberId());

    // Then
    assertThatThrownBy(() -> assignmentService.addAdvisorToAssignment(advisorAssignmentCmd))
        .isInstanceOfSatisfying(
            SpaceMemberException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(SpaceMemberError.ACTIVE_ADVISORIES_LIMIT_TOO_LOW));
  }

  @Test
  void adds_an_advisor_only_if_the_assignment_has_not_reached_its_maximum_advisors() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // an active assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive(), 0);

    // ASSIGNMENT_MAX_ADVISORS added to the assignment
    spaceMemberSeeder
        .createSpaceMembers(space, SpaceMemberModel.ofAvailableAdvisor(), ASSIGNMENT_MAX_ADVISORS)
        .forEach(advisor ->
            assignmentService.addAdvisorToAssignment(
                new AdvisorAssignmentCommand(
                    assignment.getAssignmentId(), advisor.getSpaceMemberId())));

    // an available advisor
    final SpaceMember advisor =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofAvailableAdvisor());

    // and a valid command that adds the available advisor to the assignment
    final AdvisorAssignmentCommand advisorAssignmentCmd =
        new AdvisorAssignmentCommand(assignment.getAssignmentId(), advisor.getSpaceMemberId());

    // Then
    assertThatThrownBy(() -> assignmentService.addAdvisorToAssignment(advisorAssignmentCmd))
        .isInstanceOfSatisfying(
            AssignmentException.class,
            e -> assertThat(e.domainError()).isEqualTo(AssignmentError.ADVISORS_LIMIT_REACHED));
  }

  @Test
  void successfully_removes_an_advisor_from_an_active_assignment() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // and an active assignment
    final Assignment assignment =
        assignmentSeeder.createAssignment(space, AssignmentModel.ofActive());

    // and an advisor added to the assignment
    final SpaceMember advisor =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofAvailableAdvisor());
    assignmentService.addAdvisorToAssignment(
        new AdvisorAssignmentCommand(assignment.getAssignmentId(), advisor.getSpaceMemberId()));

    // and a valid command that removes the advisor from the assignment
    final AdvisorAssignmentCommand advisorRemovalCmd =
        new AdvisorAssignmentCommand(assignment.getAssignmentId(), advisor.getSpaceMemberId());

    // When
    assignmentService.removeAdvisorFromAssignment(advisorRemovalCmd);

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                assignmentRepository.exists(
                    assignmentIs(assignment).and(userIsAdvising(advisor.getUserId())))))
        .isFalse();
  }

  @Test
  void removes_an_advisor_only_from_an_active_assignment() {
    // Given
    // an archived assignment
    final Assignment assignment = assignmentSeeder.createAssignment(AssignmentModel.ofArchived());

    // and a valid command that removes an advisor from the assignment
    final Set<SpaceMember> advisors =
        txUtils.runInNewTransaction(
            () -> spaceMemberRepository.loadAll(spaceMemberIsAdvisorToAssignment(assignment)));
    final AdvisorAssignmentCommand advisorRemovalCmd =
        new AdvisorAssignmentCommand(
            assignment.getAssignmentId(),
            GenerationContext.ofDefault()
                .faker()
                .options()
                .option(
                    advisors.stream()
                        .sorted(Comparator.comparing(SpaceMember::getIdNonNull))
                        .map(SpaceMember::getSpaceMemberId)
                        .toArray(SpaceMemberIdExt[]::new)));

    // Then
    assertThatThrownBy(() -> assignmentService.removeAdvisorFromAssignment(advisorRemovalCmd))
        .isInstanceOfSatisfying(
            AssignmentException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(AssignmentError.ARCHIVED_ADVISORS_NOT_CHANGEABLE));
  }
}
