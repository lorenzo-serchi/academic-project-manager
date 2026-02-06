/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

public final class SpaceFactory extends DomainModelFactory {

  private SpaceFactory() {}

  /**
   * Initializes a space.
   *
   * <p><Strong>Warning:</Strong> The client is expected to set the organizer for the space.
   *
   * @see Space#setOrganizer(SpaceMember)
   */
  public static Space.Builder initializeSpace(
      @Nonnull SpaceName name,
      @Nonnull String candidatePasswordHash,
      @Nonnull String advisorPasswordHash) {
    return Space.newBuilder(
        SpaceId.of(randomId()), name, candidatePasswordHash, advisorPasswordHash);
  }
}
