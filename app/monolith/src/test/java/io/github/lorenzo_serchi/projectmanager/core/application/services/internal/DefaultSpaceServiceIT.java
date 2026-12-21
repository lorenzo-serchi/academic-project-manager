/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException.SpaceError;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.PasswordHashingService;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.SpaceGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.UserSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultSpaceServiceIT extends ApplicationServiceIT {

  // TODO [test] add tests for space statistics

  private static final int PROFESSOR_MAX_SPACES = 50;

  @Inject TransactionUtils txUtils;
  @Inject UserSeeder userSeeder;
  @Inject SpaceSeeder spaceSeeder;
  @Inject SpaceGenerator spaceGenerator;
  @Inject SpaceRepository spaceRepository;
  @Inject PasswordHashingService passwordHashingService;

  // SUT
  @Inject DefaultSpaceService spaceService;

  @Test
  void successfully_creates_a_space() {
    // Given
    // a verified professor
    final User professor =
        userSeeder.createUser(UserModel.newProfessorBuilder().emailVerified(true).build());

    // a valid space creation command
    final SpaceCreationCommand spaceCreationCmd =
        spaceGenerator.generateSpaceCreationCommand(professor, SpaceModel.ofDefault()).build();

    // When
    final SpaceDto createdSpace =
        spaceService.createSpace(spaceCreationCmd, SpaceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> spaceRepository.loadById(SpaceIdExt.of(createdSpace.id()))))
        .hasValueSatisfying(space -> {
          assertThat(space.getName()).isEqualTo(spaceCreationCmd.name());
          assertThat(space.getDescription()).isEqualTo(spaceCreationCmd.description());
          assertThat(space.isLocked()).isEqualTo(spaceCreationCmd.locked());
          assertThat(space.isDiscoverable()).isEqualTo(spaceCreationCmd.discoverable());
          assertThat(space.getCandidatePasswordHash())
              .isEqualTo(passwordHashingService.hash(spaceCreationCmd.candidatePassword()));
          assertThat(space.getAdvisorPasswordHash())
              .isEqualTo(passwordHashingService.hash(spaceCreationCmd.advisorPassword()));
          assertThat(space.getOrganizerUserId()).isEqualTo(spaceCreationCmd.creatorId());
        });
  }

  @Test
  void creates_a_space_only_if_the_professor_account_email_is_verified() {
    // Given
    // an unverified professor
    final User professor =
        userSeeder.createUser(UserModel.newProfessorBuilder().emailVerified(false).build());

    // a valid space creation command
    final SpaceCreationCommand spaceCreationCmd =
        spaceGenerator.generateSpaceCreationCommand(professor, SpaceModel.ofDefault()).build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> spaceService.createSpace(spaceCreationCmd, SpaceFetchOptions.ofDefault()))
        .isInstanceOf(SpaceException.class);
  }

  @Test
  void creates_a_space_only_if_the_name_is_unique() {
    // Given
    // a verified professor
    final User professor =
        userSeeder.createUser(UserModel.newProfessorBuilder().emailVerified(true).build());

    // an existing space
    final Space existingSpace = spaceSeeder.createSpace();

    // a space creation command with name equal to that of the existing space
    final SpaceCreationCommand spaceCreationCmd =
        spaceGenerator
            .generateSpaceCreationCommand(professor, SpaceModel.ofDefault())
            .name(existingSpace.getName())
            .build();

    // Then
    assertThatThrownBy(
            () -> spaceService.createSpace(spaceCreationCmd, SpaceFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceException.class,
            e -> assertThat(e.domainError()).isEqualTo(SpaceError.EXISTS_WITH_NAME));
  }

  @Test
  void creates_a_space_only_if_the_professor_has_not_reached_their_maximum_allowed_spaces() {
    // Given
    // a verified professor
    final User professor =
        userSeeder.createUser(UserModel.newProfessorBuilder().emailVerified(true).build());

    // PROFESSOR_MAX_SPACES spaces in which the professor is an organizer
    spaceSeeder.createSpaces(professor, SpaceModel.ofDefault(), PROFESSOR_MAX_SPACES);

    // a valid space creation command
    final SpaceCreationCommand spaceCreationCmd =
        spaceGenerator.generateSpaceCreationCommand(professor, SpaceModel.ofDefault()).build();

    // TODO [test] check the exact Domain Error (once implemented)
    // Then
    assertThatThrownBy(
            () -> spaceService.createSpace(spaceCreationCmd, SpaceFetchOptions.ofDefault()))
        .isInstanceOf(SpaceException.class);
  }

  @Test
  void successfully_changes_the_space_name() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // a valid command that updates the space's name
    final SpaceUpdateCommand updateCmd =
        SpaceUpdateCommand.newBuilder(space.getSpaceId())
            .name(ModelGenerator.fromModel(SpaceModel.ofDefault()).generateField(SpaceModel::name))
            .build();

    // When
    spaceService.updateSpace(updateCmd, SpaceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> spaceRepository.loadById(space.getSpaceId()).map(Space::getName)))
        .contains(updateCmd.name().get());
  }

  @Test
  void changes_the_space_name_only_if_the_new_name_is_unique() {
    // Given
    // two spaces
    final Space firstSpace = spaceSeeder.createSpace();
    final Space secondSpace = spaceSeeder.createSpace();

    // a command that updates the second space's name to that of the first
    final SpaceUpdateCommand updateCmd =
        SpaceUpdateCommand.newBuilder(secondSpace.getSpaceId()).name(firstSpace.getName()).build();

    // Then
    assertThatThrownBy(() -> spaceService.updateSpace(updateCmd, SpaceFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceException.class,
            e -> assertThat(e.domainError()).isEqualTo(SpaceError.EXISTS_WITH_NAME));
  }

  @Test
  void successfully_changes_the_space_description() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // a valid command that updates the space's description
    final SpaceUpdateCommand updateCmd =
        SpaceUpdateCommand.newBuilder(space.getSpaceId())
            .description(
                ModelGenerator.fromModel(SpaceModel.ofDefault())
                    .generateField(SpaceModel::description))
            .build();

    // When
    final SpaceDto updatedSpace =
        spaceService.updateSpace(updateCmd, SpaceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> spaceRepository.loadById(space.getSpaceId()).map(Space::getDescription)))
        .contains(updateCmd.description().get());
  }

  @Test
  void successfully_locks_the_space() {
    // Given
    // an unlocked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofUnlocked());

    // a valid command that locks the space
    final SpaceUpdateCommand updateCmd =
        SpaceUpdateCommand.newBuilder(space.getSpaceId()).locked(true).build();

    // When
    spaceService.updateSpace(updateCmd, SpaceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> spaceRepository.loadById(space.getSpaceId()).map(Space::isLocked)))
        .contains(true);
  }

  @Test
  void successfully_unlocks_the_space() {
    // Given
    // a locked space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofLocked());

    // a valid command that unlocks the space
    final SpaceUpdateCommand updateCmd =
        SpaceUpdateCommand.newBuilder(space.getSpaceId()).locked(false).build();

    // When
    spaceService.updateSpace(updateCmd, SpaceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> spaceRepository.loadById(space.getSpaceId()).map(Space::isLocked)))
        .contains(false);
  }

  @Test
  void successfully_hides_the_space() {
    // Given
    // a discoverable space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofDiscoverable());

    // a valid command that hides the space
    final SpaceUpdateCommand updateCmd =
        SpaceUpdateCommand.newBuilder(space.getSpaceId()).discoverable(false).build();

    // When
    spaceService.updateSpace(updateCmd, SpaceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> spaceRepository.loadById(space.getSpaceId()).map(Space::isDiscoverable)))
        .contains(false);
  }

  @Test
  void successfully_makes_the_space_discoverable() {
    // Given
    // a hidden space
    final Space space = spaceSeeder.createSpace(SpaceModel.ofHidden());

    // a valid command that makes the space discoverable
    final SpaceUpdateCommand updateCmd =
        SpaceUpdateCommand.newBuilder(space.getSpaceId()).discoverable(true).build();

    // When
    spaceService.updateSpace(updateCmd, SpaceFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> spaceRepository.loadById(space.getSpaceId()).map(Space::isDiscoverable)))
        .contains(true);
  }
}
