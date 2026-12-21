/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

public final class SpaceMemberFactory extends DomainModelFactory {

  private SpaceMemberFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull SpaceMember initializeAdvisor(
      @Nonnull Space space,
      @Nonnull User user,
      @Nonnull Integer activeAdvisoriesLimit,
      @Nonnull Instant now) {
    return SpaceMember.newBuilder(
            SpaceMemberIdExt.of(randomId()), space, user, SpaceRole.ADVISOR, now)
        .activeAdvisoriesLimit(activeAdvisoriesLimit)
        .build();
  }

  public static @Nonnull SpaceMember initializeCandidate(
      @Nonnull Space space, @Nonnull User user, @Nonnull Instant now) {
    return SpaceMember.newBuilder(
            SpaceMemberIdExt.of(randomId()), space, user, SpaceRole.CANDIDATE, now)
        .build();
  }

  public static @Nonnull SpaceMember initializeOrganizer(
      @Nonnull Space space, @Nonnull User user, @Nonnull Instant now) {
    return SpaceMember.newBuilder(
            SpaceMemberIdExt.of(randomId()), space, user, SpaceRole.ORGANIZER, now)
        .build();
  }
}
