/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.space;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;

public final class SpaceFactory extends DomainModelFactory {

  private SpaceFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull Space.Builder newSpacebuilder(
      @Nonnull SpaceName name,
      @Nonnull String candidatePasswordHash,
      @Nonnull String advisorPasswordHash,
      @Nonnull User creator,
      @Nonnull Instant now) {
    return Space.newBuilder(
        SpaceIdExt.of(randomId()), name, candidatePasswordHash, advisorPasswordHash, creator, now);
  }
}
