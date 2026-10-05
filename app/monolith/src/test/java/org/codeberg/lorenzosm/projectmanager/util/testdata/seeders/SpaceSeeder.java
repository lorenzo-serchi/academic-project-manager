/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.SpaceGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.UserModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.FakeInstant;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.InstantUtils;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional(TxType.REQUIRES_NEW)
public class SpaceSeeder {

  private final EntityManager em;
  private final UserSeeder userSeeder;
  private final SpaceMemberSeeder spaceMemberSeeder;
  private final SpaceGenerator spaceGenerator;

  @Inject
  SpaceSeeder(
      @Nonnull EntityManager em,
      @Nonnull UserSeeder userSeeder,
      @Nonnull SpaceMemberSeeder spaceMemberSeeder,
      @Nonnull SpaceGenerator spaceGenerator) {
    this.em = em;
    this.userSeeder = userSeeder;
    this.spaceMemberSeeder = spaceMemberSeeder;
    this.spaceGenerator = spaceGenerator;
  }

  public @Nonnull Set<Space> createSpaces(@Nonnull User professor, @Nonnull SpaceModel spaceModel) {
    return spaceGenerator.generateSpaces(professor, spaceModel);
  }

  public @Nonnull Set<Space> createSpaces(@Nonnull SpaceModel spaceModel) {
    final User professor = userSeeder.createProfessor();
    return spaceGenerator.generateSpaces(professor, spaceModel);
  }

  public @Nonnull Set<Space> createSpacesBeforeCutoff(@Nonnull Instant cutoff) {
    final User professor =
        userSeeder.createUser(
            UserModel.ofProfessor(),
            TimeRange.of(FakeInstant.MIN, InstantUtils.randomBefore(cutoff)));
    return spaceGenerator.generateSpaces(
        professor, SpaceModel.ofDefault(), TimeRange.of(professor.getCreatedAt(), cutoff));
  }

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
    final Set<Space> spaces = spaceGenerator.generateSpaces(professor, SpaceModel.ofDefault());
    em.flush();
    spaceMemberSeeder.createSpaceMembers(spaces, student);
    return spaces;
  }

  public @Nonnull Space createSpace() {
    final User professor = userSeeder.createProfessor();
    return spaceGenerator.generateSpace(professor, SpaceModel.ofDefault());
  }
}
