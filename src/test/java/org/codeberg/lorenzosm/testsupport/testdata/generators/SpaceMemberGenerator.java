/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators;

import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomAfterOrAt;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceMemberModels.ADVISOR_MODEL;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceMemberModels.CANDIDATE_MODEL;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceMemberModels.ORGANIZER_MODEL;
import static org.instancio.Assign.valueOf;
import static org.instancio.Select.field;

import jakarta.annotation.Nonnull;
import java.util.Set;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Instancio;
import org.instancio.Model;

public final class SpaceMemberGenerator {

  private SpaceMemberGenerator() {}

  private static @Nonnull Model<SpaceMember> validSpaceMemberModel(
      @Nonnull Model<SpaceMember> spaceMemberModel, @Nonnull Space space, @Nonnull User user) {
    return Instancio.of(spaceMemberModel)
        .set(field(SpaceMember::getSpace), space)
        .set(field("user"), user)
        .set(field(SpaceMember::getUserId), user.getUserId())
        .assign(
            valueOf(field(SpaceMember::getSpace))
                .to(field(SpaceMember::getJoinedAt))
                .as((Space s) -> randomAfterOrAt(s.getCreatedAt(), user.getCreatedAt())))
        .toModel();
  }

  public static @Nonnull SpaceMember generateAdvisorOrCandidate(
      @Nonnull Space space, @Nonnull User user, boolean advisor) {
    if (advisor) {
      return generateAdvisor(space, user);
    } else {
      return generateCandidate(space, user);
    }
  }

  public static @Nonnull SpaceMember generateAdvisor(@Nonnull Space space, @Nonnull User user) {
    return Instancio.of(validSpaceMemberModel(ADVISOR_MODEL, space, user)).create();
  }

  public static @Nonnull SpaceMember generateCandidate(@Nonnull Space space, @Nonnull User user) {
    return Instancio.of(validSpaceMemberModel(CANDIDATE_MODEL, space, user)).create();
  }

  public static @Nonnull SpaceMember generateOrganizer(@Nonnull Space space, @Nonnull User user) {
    return Instancio.of(validSpaceMemberModel(ORGANIZER_MODEL, space, user))
        .set(field(SpaceMember::getJoinedAt), space.getCreatedAt())
        .create();
  }

  /** Randomly generates an advisor (p=0.2) or candidate (p=0.8). */
  public static @Nonnull SpaceMember generateAdvisorOrCandidate(
      @Nonnull Space space, @Nonnull User user) {
    final Model<SpaceMember> advisorOrCandidate;
    if (FakerFactory.fromInstancio().random().nextDouble() > 0.8) {
      advisorOrCandidate = ADVISOR_MODEL;
    } else {
      advisorOrCandidate = CANDIDATE_MODEL;
    }
    return Instancio.of(validSpaceMemberModel(advisorOrCandidate, space, user)).create();
  }

  /**
   * Generates a space member (with either advisor - 20% chance - or candidate - 80% chance -role)
   * for the {@code spaces} according to a Binomial distribution (p=0.5).
   *
   * <p>That is to say: a space member is created for a given space with a probability of 0.5.
   */
  public static @Nonnull Set<SpaceMember> generateAdvisorOrCandidate(
      @Nonnull Set<Space> spaces, @Nonnull User user) {
    final Faker faker = FakerFactory.fromInstancio();
    return spaces.stream()
        .filter(space -> faker.random().nextBoolean())
        .map(space -> generateAdvisorOrCandidate(space, user))
        .collect(Collectors.toSet());
  }
}
