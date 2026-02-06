/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators;

import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomAfterOrAt;
import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomBetween;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceModels.SPACE_MODEL;
import static org.instancio.Select.field;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.instancio.Instancio;
import org.instancio.Model;

public final class SpaceGenerator {

  private SpaceGenerator() {}

  public static @Nonnull Set<Space> generateSpacesBeforeCutoff(
      @Nonnull Model<Space> spaceModel,
      @Nonnull User professor,
      int spaceCount,
      @Nonnull Instant cutoff) {
    if (cutoff.isBefore(professor.getCreatedAt())) {
      throw new IllegalArgumentException("Cutoff for space must be after professor creation date.");
    }
    return Instancio.ofSet(spaceModel)
        .size(spaceCount)
        .supply(field(Space::getCreatedAt),
            random -> randomBetween(professor.getCreatedAt(), cutoff))
        .create();
  }

  public static @Nonnull Set<Space> generateSpacesAfterOrAtCutoff(
      @Nonnull Model<Space> spaceModel,
      @Nonnull User professor,
      int spaceCount,
      @Nonnull Instant cutoff) {
    return Instancio.ofSet(spaceModel)
        .size(spaceCount)
        .supply(field(Space::getCreatedAt),
            random -> randomAfterOrAt(professor.getCreatedAt(), cutoff))
        .create();
  }

  public static @Nonnull Set<Space> generateSpaces(
      @Nonnull Model<Space> spaceModel, @Nonnull User professor, int spaceCount) {
    return Instancio.ofSet(spaceModel)
        .size(spaceCount)
        .supply(field(Space::getCreatedAt), random -> randomAfterOrAt(professor.getCreatedAt()))
        .create();
  }

  public static @Nonnull Space generateSpace() {
    return Instancio.of(SPACE_MODEL).create();
  }

  public static @Nonnull Space generateSpace(@Nonnull Model<Space> spaceModel) {
    return Instancio.of(spaceModel).create();
  }
}
