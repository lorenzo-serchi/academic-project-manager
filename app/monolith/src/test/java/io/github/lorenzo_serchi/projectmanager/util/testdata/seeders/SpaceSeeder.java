/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.SpaceGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.SpaceMemberGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional
public class SpaceSeeder {

  private final EntityManager em;
  private final UserSeeder userSeeder;
  private final SpaceMemberSeeder spaceMemberSeeder;
  private final SpaceGenerator spaceGenerator;
  private final SpaceMemberGenerator spaceMemberGenerator;

  @Inject
  SpaceSeeder(
      @Nonnull EntityManager em,
      @Nonnull UserSeeder userSeeder,
      @Nonnull SpaceMemberSeeder spaceMemberSeeder,
      @Nonnull SpaceGenerator spaceGenerator,
      @Nonnull SpaceMemberGenerator spaceMemberGenerator) {
    this.em = em;
    this.userSeeder = userSeeder;
    this.spaceMemberSeeder = spaceMemberSeeder;
    this.spaceGenerator = spaceGenerator;
    this.spaceMemberGenerator = spaceMemberGenerator;
  }

  public @Nonnull Set<Space> createSpaces(@Nonnull User professor, @Nonnull SpaceModel spaceModel) {
    return spaceGenerator.generateSpaces(professor, spaceModel);
  }

  public @Nonnull Set<Space> createSpaces(
      @Nonnull User professor, @Nonnull SpaceModel spaceModel, int count) {
    return spaceGenerator.generateSpaces(professor, spaceModel, count);
  }

  public @Nonnull Set<Space> createSpaces(@Nonnull SpaceModel spaceModel) {
    final User professor = userSeeder.createProfessor();
    return spaceGenerator.generateSpaces(professor, spaceModel);
  }

  public @Nonnull Set<Space> createSpaces(@Nonnull User professor) {
    return spaceGenerator.generateSpaces(professor, SpaceModel.ofDefault());
  }

  // TODO [test] use TimeRange
  public @Nonnull Space createSpaceBeforeCutoff(@Nonnull Instant cutoff) {
    final User professor =
        userSeeder.createUser(
            UserModel.ofProfessor(),
            TimeRange.of(FakeInstant.MIN, InstantUtils.randomBefore(cutoff)));
    return spaceGenerator.generateSpace(
        professor, SpaceModel.ofDefault(), TimeRange.of(professor.getCreatedAt(), cutoff));
  }

  // FIXME [test] use TimeRange
  public @Nonnull Set<Space> createSpacesBeforeCutoff(@Nonnull Instant cutoff) {
    final User professor =
        userSeeder.createUser(
            UserModel.ofProfessor(),
            TimeRange.of(FakeInstant.MIN, InstantUtils.randomBefore(cutoff)));
    return spaceGenerator.generateSpaces(
        professor, SpaceModel.ofDefault(), TimeRange.of(professor.getCreatedAt(), cutoff));
  }

  // FIXME [test] use TimeRange
  public @Nonnull Space createSpaceAfterOrAtCutoff(@Nonnull Instant cutoff) {
    final User professor =
        userSeeder.createUser(
            UserModel.ofProfessor(),
            TimeRange.of(FakeInstant.MIN, InstantUtils.randomBefore(cutoff)));
    return spaceGenerator.generateSpace(
        professor, SpaceModel.ofDefault(), TimeRange.of(cutoff, FakeInstant.PAST));
  }

  // FIXME [test] use TimeRange
  public @Nonnull Set<Space> createSpacesAfterOrAtCutoff(@Nonnull Instant cutoff) {
    final User professor =
        userSeeder.createUser(
            UserModel.ofProfessor(),
            TimeRange.of(FakeInstant.MIN, InstantUtils.randomBefore(cutoff)));
    return spaceGenerator.generateSpaces(
        professor, SpaceModel.ofDefault(), TimeRange.of(cutoff, FakeInstant.PAST));
  }

  public @Nonnull Set<Space> createSpaces() {
    final User professor = userSeeder.createProfessor();
    return spaceGenerator.generateSpaces(professor, SpaceModel.ofDefault());
  }

  public @Nonnull Set<Space> createSpacesAndAdd(@Nonnull User student) {
    final User professor = userSeeder.createProfessor();
    final Set<Space> spaces = spaceGenerator.generateSpaces(professor, SpaceModel.ofJoinable());
    spaceMemberSeeder.createSpaceMembers(spaces, student);
    return spaces;
  }

  public @Nonnull Space createSpace(@Nonnull SpaceModel spaceModel) {
    final User professor = userSeeder.createProfessor();
    return spaceGenerator.generateSpace(professor, spaceModel);
  }

  public @Nonnull Space createSpaceAndAdd(@Nonnull SpaceModel spaceModel, @Nonnull User student) {
    return doCreateSpaceAndAdd(spaceModel, student);
  }

  public @Nonnull Space createSpaceAndAdd(@Nonnull User student) {
    return doCreateSpaceAndAdd(SpaceModel.ofDefault(), student);
  }

  private @Nonnull Space doCreateSpaceAndAdd(
      @Nonnull SpaceModel spaceModel, @Nonnull User student) {
    final User professor = userSeeder.createProfessor();
    final Space space = spaceGenerator.generateSpace(professor, spaceModel);
    em.flush();
    spaceMemberGenerator.generateSpaceMember(space, student, SpaceMemberModel.ofDefault());
    return space;
  }

  public @Nonnull Space createSpace() {
    final User professor = userSeeder.createProfessor();
    return spaceGenerator.generateSpace(professor, SpaceModel.ofDefault());
  }
}
