/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.user.User;

public final class SpaceMemberFactory extends DomainModelFactory {

  private SpaceMemberFactory() {}

  public static @Nonnull SpaceMember initializeAdvisor(
      @Nonnull Space space, @Nonnull User user, @Nullable Integer maxAdvisableTasks) {
    return SpaceMember.newBuilder(SpaceMemberId.of(randomId()), space, user, SpaceRole.ADVISOR)
        .maxAdvisableTasks(maxAdvisableTasks)
        .build();
  }

  public static @Nonnull SpaceMember initializeCandidate(@Nonnull Space space, @Nonnull User user) {
    return SpaceMember.newBuilder(SpaceMemberId.of(randomId()), space, user, SpaceRole.CANDIDATE)
        .build();
  }

  public static @Nonnull SpaceMember initializeOrganizer(@Nonnull Space space, @Nonnull User user) {
    return SpaceMember.newBuilder(SpaceMemberId.of(randomId()), space, user, SpaceRole.ORGANIZER)
        .build();
  }
}
