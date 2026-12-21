/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space;

import static org.assertj.core.api.Assertions.assertThat;
import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.either;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsDiscoverable;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsHidden;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsLocked;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsNotDiscoverable;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceNameContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.userIsMemberOfTheSpace;
import static io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils.randomBefore;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.TestUtils;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.UserSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import org.junit.jupiter.api.Test;

@QuarkusTest
class JpaSpaceRepositoryIT extends JpaRepositoryIT {

  @Inject TransactionUtils txUtils;
  @Inject SpaceSeeder spaceSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject UserSeeder userSeeder;

  // SUT
  @Inject JpaSpaceRepository spaceRepository;

  @Test
  void finds_all_spaces_with_id_from_a_set() {
    // Given
    final Set<Space> targetSpaces = spaceSeeder.createSpaces();
    spaceSeeder.createSpaces();

    // When
    final Set<Space> retrievedSpaces =
        txUtils.runInNewTransaction(() ->
            spaceRepository.loadAll(
                spaceIdIsIn(
                    targetSpaces.stream().map(Space::getSpaceId).collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedSpaces).containsExactlyInAnyOrderElementsOf(targetSpaces);
  }

  @Test
  void finds_all_spaces_with_name_containing_a_substring() {
    // Given
    final String substring = GenerationContext.ofDefault().faker().text().text(1, 10);

    // spaces with name containing the substring
    final SpaceModel targetSpaceModel =
        SpaceModel.newBuilder()
            .name(ctx ->
                SpaceName.of(
                    TestUtils.insertSubstringWithRandomCapitalization(
                        SpaceModel.getDefaultName().generate(ctx).getText(), substring, ctx)))
            .build();
    final Set<Space> targetSpaces = spaceSeeder.createSpaces(targetSpaceModel);

    // spaces with name not containing the substring
    final SpaceModel nonTargetSpaceModel =
        SpaceModel.newBuilder()
            .name(ctx ->
                SpaceName.of(
                    Pattern.compile(Pattern.quote(substring), Pattern.CASE_INSENSITIVE)
                        .matcher(SpaceModel.getDefaultName().generate(ctx).getText())
                        .replaceAll("")))
            .build();
    spaceSeeder.createSpaces(nonTargetSpaceModel);

    // When
    final Set<Space> retrievedSpaces =
        txUtils.runInNewTransaction(() -> spaceRepository.loadAll(spaceNameContains(substring)));

    // Then
    assertThat(retrievedSpaces).containsExactlyInAnyOrderElementsOf(targetSpaces);
  }

  @Test
  void finds_all_spaces_created_before_a_cutoff() {
    // Given
    final Instant cutoff = InstantUtils.randomInPast();

    // spaces created before cutoff
    final Set<Space> targetSpaces = spaceSeeder.createSpacesBeforeCutoff(cutoff);

    // spaces created after or exactly at cutoff
    spaceSeeder.createSpacesAfterOrAtCutoff(cutoff);

    // When
    final Set<Space> retrievedSpaces =
        txUtils.runInNewTransaction(() -> spaceRepository.loadAll(spaceIsCreatedBefore(cutoff)));

    // Then
    assertThat(retrievedSpaces).containsExactlyInAnyOrderElementsOf(targetSpaces);
  }

  @Test
  void finds_all_spaces_created_after_or_exactly_at_a_cutoff() {
    // Given
    final Instant cutoff = randomBefore(FakeInstant.PAST);

    // spaces created after or exactly at cutoff
    final Set<Space> targetSpaces = spaceSeeder.createSpacesAfterOrAtCutoff(cutoff);

    // spaces created before cutoff
    spaceSeeder.createSpacesBeforeCutoff(cutoff);

    // When
    final Set<Space> retrievedSpaces =
        txUtils.runInNewTransaction(() -> spaceRepository.loadAll(spaceIsCreatedAfterOrAt(cutoff)));

    // Then
    assertThat(retrievedSpaces).containsExactlyInAnyOrderElementsOf(targetSpaces);
  }

  @Test
  void finds_all_locked_spaces() {
    // Given
    // locked spaces
    final Set<Space> targetSpaces = spaceSeeder.createSpaces(SpaceModel.ofLocked());

    // unlocked spaces
    spaceSeeder.createSpaces(SpaceModel.ofUnlocked());

    // When
    final Set<Space> retrievedSpaces =
        txUtils.runInNewTransaction(() -> spaceRepository.loadAll(spaceIsLocked()));

    // Then
    assertThat(retrievedSpaces).containsExactlyInAnyOrderElementsOf(targetSpaces);
  }

  @Test
  void finds_all_hidden_spaces() {
    // Given
    // hidden spaces
    final Set<Space> targetSpaces = spaceSeeder.createSpaces(SpaceModel.ofHidden());

    // discoverable spaces
    spaceSeeder.createSpaces(SpaceModel.ofDiscoverable());

    // When
    final Set<Space> retrievedSpaces =
        txUtils.runInNewTransaction(() -> spaceRepository.loadAll(spaceIsHidden()));

    // Then
    assertThat(retrievedSpaces).containsExactlyInAnyOrderElementsOf(targetSpaces);
  }

  @Test
  void finds_all_spaces_where_a_student_is_a_member() {
    // Given
    // a student
    final User student = userSeeder.createStudent();

    // spaces where the student is a member
    final Set<Space> targetSpaces = spaceSeeder.createSpaces();
    spaceMemberSeeder.createSpaceMembers(targetSpaces, student);

    // spaces where the student is not a member
    spaceSeeder.createSpaces();

    // When
    final Set<Space> retrievedSpaces =
        txUtils.runInNewTransaction(
            () -> spaceRepository.loadAll(userIsMemberOfTheSpace(student.getUserId())));

    // Then
    assertThat(retrievedSpaces).containsExactlyInAnyOrderElementsOf(targetSpaces);
  }

  @Test
  void finds_all_discoverable_spaces_or_those_where_a_student_is_a_member() {
    // Given
    // a student
    final User student = userSeeder.createStudent();

    // discoverable spaces
    final Set<Space> discoverableSpaces = spaceSeeder.createSpaces(SpaceModel.ofDiscoverable());

    // spaces where the student is a member
    final Set<Space> joinedSpaces = spaceSeeder.createSpacesAndAdd(student);
    final Set<Space> targetSpaces =
        Stream.concat(joinedSpaces.stream(), discoverableSpaces.stream())
            .collect(Collectors.toSet());

    // hidden spaces
    spaceSeeder.createSpaces(SpaceModel.ofHidden());

    // When
    final Set<Space> retrievedSpaces =
        txUtils.runInNewTransaction(() ->
            spaceRepository.loadAll(
                either(
                    spaceIsDiscoverable(),
                    spaceIsNotDiscoverable().and(userIsMemberOfTheSpace(student.getUserId())))));

    // Then
    assertThat(retrievedSpaces).containsExactlyInAnyOrderElementsOf(targetSpaces);
  }

  // TODO [test] add missing filters
}
