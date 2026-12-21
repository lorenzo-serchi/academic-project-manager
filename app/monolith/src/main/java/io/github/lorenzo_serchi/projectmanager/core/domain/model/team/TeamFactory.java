/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

public final class TeamFactory extends DomainModelFactory {

  private TeamFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull Team.Builder newTeamBuilder(
      @Nonnull SpaceMember creator, @Nonnull Instant now) {
    return Team.newBuilder(TeamIdExt.of(randomId()), creator, now);
  }
}
