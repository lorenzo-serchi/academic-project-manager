/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIdIs;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException.SpaceError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException.SpaceMemberError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.SpaceMemberGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AssignmentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.UserSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultSpaceMemberServiceIT extends ApplicationServiceIT {

  private static final int SPACE_MAX_MEMBERS = 1000;

  @Inject TransactionUtils txUtils;
  @Inject UserSeeder userSeeder;
  @Inject SpaceSeeder spaceSeeder;
  @Inject AssignmentSeeder assignmentSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject SpaceMemberGenerator spaceMemberGenerator;
  @Inject SpaceMemberRepository spaceMemberRepository;

  // SUT
  @Inject DefaultSpaceMemberService spaceMemberService;

  @Test
  void successfully_creates_a_space_member() {
    // Given
    // a verified student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // an unlocked and discoverable space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // a valid space member creation command
    final SpaceMemberCreationCommand spaceMemberCreationCmd =
        spaceMemberGenerator
            .generateSpaceMemberCreationCmd(student, space, SpaceMemberModel.ofDefault())
            .build();

    // When
    final SpaceMemberDto spaceMember =
        spaceMemberService.createSpaceMember(
            spaceMemberCreationCmd, SpaceMemberFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                spaceMemberRepository.exists(
                    spaceMemberIdIs(SpaceMemberIdExt.of(spaceMember.id())))))
        .isTrue();
  }

  @Test
  void creates_a_space_member_only_if_the_student_account_email_is_verified() {
    // Given
    // an unverified student
    final User student = userSeeder.createUser(UserModel.ofUnVerifiedStudent());

    // an unlocked and discoverable space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // a valid space member creation command
    final SpaceMemberCreationCommand spaceMemberCreationCmd =
        spaceMemberGenerator
            .generateSpaceMemberCreationCmd(student, space, SpaceMemberModel.ofDefault())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() ->
            spaceMemberService.createSpaceMember(
                spaceMemberCreationCmd, SpaceMemberFetchOptions.ofDefault()))
        .isInstanceOf(SpaceMemberException.class);
  }

  @Test
  void creates_a_space_member_only_if_the_space_is_unlocked() {
    // Given
    // a verified student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // a discoverable but locked space
    final Space space =
        spaceSeeder.createSpace(SpaceModel.newBuilder().locked(true).discoverable(true).build());

    // a valid space member creation command
    final SpaceMemberCreationCommand spaceMemberCreationCmd =
        spaceMemberGenerator
            .generateSpaceMemberCreationCmd(student, space, SpaceMemberModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(() ->
            spaceMemberService.createSpaceMember(
                spaceMemberCreationCmd, SpaceMemberFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceMemberException.class,
            e ->
                assertThat(e.domainError())
                    .isEqualTo(SpaceMemberError.NOT_CREATABLE_IN_LOCKED_SPACE));
  }

  @Test
  void creates_a_space_member_only_if_the_space_is_discoverable() {
    // Given
    // a verified student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // an unlocked but hidden space
    final Space space =
        spaceSeeder.createSpace(SpaceModel.newBuilder().locked(false).discoverable(false).build());

    // a valid space member creation command
    final SpaceMemberCreationCommand spaceMemberCreationCmd =
        spaceMemberGenerator
            .generateSpaceMemberCreationCmd(student, space, SpaceMemberModel.ofDefault())
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() ->
            spaceMemberService.createSpaceMember(
                spaceMemberCreationCmd, SpaceMemberFetchOptions.ofDefault()))
        .isInstanceOf(SpaceMemberException.class);
  }

  @Test
  void creates_a_space_member_only_if_the_student_is_not_already_a_member() {
    // Given
    // a verified student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // a discoverable and unlocked space in which the student is a member
    final Space space = spaceSeeder.createSpaceAndAdd(SpaceModel.ofJoinable(), student);

    // a valid space member creation command
    final SpaceMemberCreationCommand spaceMemberCreationCmd =
        spaceMemberGenerator
            .generateSpaceMemberCreationCmd(student, space, SpaceMemberModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(() ->
            spaceMemberService.createSpaceMember(
                spaceMemberCreationCmd, SpaceMemberFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceMemberException.class,
            e -> assertThat(e.domainError()).isEqualTo(SpaceMemberError.EXISTS_WITH_USER));
  }

  @Disabled("Slow test: creating SPACE_MAX_MEMBERS takes too long (~30s)")
  @Test
  void creates_a_space_member_only_if_the_space_has_not_reached_its_maximum_members() {
    // Given
    // a verified student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // a discoverable and unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // SPACE_MAX_MEMBERS members in the space
    spaceMemberSeeder.createSpaceMembers(space, SPACE_MAX_MEMBERS - 1); // exclude the organizer

    // a valid space member creation command
    final SpaceMemberCreationCommand spaceMemberCreationCmd =
        spaceMemberGenerator
            .generateSpaceMemberCreationCmd(student, space, SpaceMemberModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(() ->
            spaceMemberService.createSpaceMember(
                spaceMemberCreationCmd, SpaceMemberFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceException.class,
            e -> assertThat(e.domainError()).isEqualTo(SpaceError.MEMBERS_LIMIT_REACHED));
  }

  @Test
  void successfully_changes_the_space_member_about_for_a_student() {
    // Given
    // a verified student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // a discoverable and unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // the space member corresponding to the student in the space
    final SpaceMember spaceMember = spaceMemberSeeder.createSpaceMember(space, student);

    // a valid command that updates the space member's about
    final SpaceMemberUpdateCommand updateCmd =
        SpaceMemberUpdateCommand.newBuilder(spaceMember.getSpaceMemberId())
            .about(
                ModelGenerator.fromModel(SpaceMemberModel.ofDefault())
                    .generateField(SpaceMemberModel::about))
            .build();

    // When
    spaceMemberService.updateSpaceMember(updateCmd, SpaceMemberFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                spaceMemberRepository
                    .loadById(spaceMember.getSpaceMemberId())
                    .orElseThrow()
                    .getAbout()))
        .isEqualTo(updateCmd.about().get());
  }

  @Test
  void successfully_changes_the_space_member_about_for_the_organizer() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // the space organizer
    final SpaceMember spaceOrganizer = space.getOrganizer();

    // a valid command that updates the organizer's about
    final SpaceMemberUpdateCommand updateCmd =
        SpaceMemberUpdateCommand.newBuilder(spaceOrganizer.getSpaceMemberId())
            .about(
                ModelGenerator.fromModel(SpaceMemberModel.ofDefault())
                    .generateField(SpaceMemberModel::about))
            .build();

    // When
    spaceMemberService.updateSpaceMember(updateCmd, SpaceMemberFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                spaceMemberRepository
                    .loadById(spaceOrganizer.getSpaceMemberId())
                    .orElseThrow()
                    .getAbout()))
        .isEqualTo(updateCmd.about().get());
  }

  @Test
  void changes_the_space_member_about_only_if_the_member_has_not_left_the_space() {
    // Given
    // a verified student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // a discoverable and unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // a space member corresponding to the student in the space that has left the space
    final SpaceMember spaceMember = spaceMemberSeeder.createSpaceMember(space, student);
    spaceMemberService.leaveSpace(spaceMember.getSpaceMemberId());

    // a valid command that updates the space member's about
    final SpaceMemberUpdateCommand updateCmd =
        SpaceMemberUpdateCommand.newBuilder(spaceMember.getSpaceMemberId())
            .about(
                ModelGenerator.fromModel(SpaceMemberModel.ofDefault())
                    .generateField(SpaceMemberModel::about))
            .build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() ->
            spaceMemberService.updateSpaceMember(updateCmd, SpaceMemberFetchOptions.ofDefault()))
        .isInstanceOf(SpaceMemberException.class);
  }

  @Test
  void successfully_changes_the_active_advisories_limit_for_an_advisor() {
    // Given
    // a verified student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // a discoverable and unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // the advisor corresponding to the student in the space
    final SpaceMember advisor =
        spaceMemberSeeder.createSpaceMember(space, student, SpaceMemberModel.ofAdvisor());

    // a valid command that updates the advisor's active advisories limit
    final SpaceMemberUpdateCommand updateCmd =
        SpaceMemberUpdateCommand.newBuilder(advisor.getSpaceMemberId())
            .activeAdvisoriesLimit(
                ModelGenerator.fromModel(SpaceMemberModel.ofDefault())
                    .generateField(SpaceMemberModel::activeAdvisoriesLimit))
            .build();

    // When
    spaceMemberService.updateSpaceMember(updateCmd, SpaceMemberFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                spaceMemberRepository
                    .loadById(advisor.getSpaceMemberId())
                    .orElseThrow()
                    .getActiveAdvisoriesLimit()))
        .isEqualTo(updateCmd.activeAdvisoriesLimit().get());
  }

  @Test
  void changes_the_advisor_active_advisories_limit_only_if_the_member_has_not_left_the_space() {
    // Given
    // a verified student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // a discoverable and unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());

    // the advisor corresponding to the student in the space that has left the space
    final SpaceMember advisor =
        spaceMemberSeeder.createSpaceMember(space, student, SpaceMemberModel.ofAdvisor());
    spaceMemberService.leaveSpace(advisor.getSpaceMemberId());

    // a valid command that updates the advisor's active advisories limit
    final SpaceMemberUpdateCommand updateCmd =
        SpaceMemberUpdateCommand.newBuilder(advisor.getSpaceMemberId())
            .activeAdvisoriesLimit(
                ModelGenerator.fromModel(SpaceMemberModel.ofDefault())
                    .generateField(SpaceMemberModel::activeAdvisoriesLimit))
            .build();

    // When
    spaceMemberService.updateSpaceMember(updateCmd, SpaceMemberFetchOptions.ofDefault());

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(() ->
            spaceMemberService.updateSpaceMember(updateCmd, SpaceMemberFetchOptions.ofDefault()))
        .isInstanceOf(SpaceMemberException.class);
  }

  @Test
  void successfully_marks_an_advisor_as_left() {
    // Given
    // an advisor
    final SpaceMember advisor = spaceMemberSeeder.createSpaceMember(SpaceMemberModel.ofAdvisor());

    // When
    spaceMemberService.leaveSpace(advisor.getSpaceMemberId());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                spaceMemberRepository
                    .loadById(advisor.getSpaceMemberId())
                    .map(SpaceMember::getLeftAt)))
        .isNotNull();
  }

  @Test
  void marks_a_candidate_as_left_even_if_they_are_active() {
    // Given
    final SpaceMemberIdExt candidateId =
        txUtils.runInNewTransaction(() -> {
          // a candidate
          final SpaceMember candidate =
              spaceMemberSeeder.createSpaceMember(SpaceMemberModel.ofCandidate());

          // with an active assignment
          assignmentSeeder.createAssignment(candidate, AssignmentModel.ofActive());

          return candidate.getSpaceMemberId();
        });

    // Then
    assertThatNoException().isThrownBy(() -> spaceMemberService.leaveSpace(candidateId));
    assertThat(
            txUtils.runInNewTransaction(
                () -> spaceMemberRepository.loadById(candidateId).map(SpaceMember::getLeftAt)))
        .isNotNull();
  }

  // TODO [test] add tests for #loadSpaceMember and #constructDto
}
