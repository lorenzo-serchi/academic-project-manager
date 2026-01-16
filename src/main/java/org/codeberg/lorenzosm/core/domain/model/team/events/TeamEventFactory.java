/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.DomainEventFactory;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class TeamEventFactory extends DomainEventFactory {

  private TeamEventFactory() {}

  public static @Nonnull TeamCreated teamCreated(@Nonnull TeamId teamId, @Nonnull SpaceId spaceId) {
    return new TeamCreated(randomId(), Instant.now(), teamId, spaceId);
  }

  public static @Nonnull TeamMemberCreated teamMemberCreated(
      @Nonnull TeamId teamId, @Nonnull UserId userId) {
    return new TeamMemberCreated(randomId(), Instant.now(), teamId, userId);
  }

  public static @Nonnull TeamMemberDeleted teamMemberDeleted(
      @Nonnull TeamId teamId, @Nonnull UserId userId) {
    return new TeamMemberDeleted(randomId(), Instant.now(), teamId, userId);
  }

  public static @Nonnull TeamVerified teamVerified(
      @Nonnull TeamId teamId, @Nonnull UserId teamLeaderUserId) {
    return new TeamVerified(randomId(), Instant.now(), teamId, teamLeaderUserId);
  }

  public static @Nonnull TeamAssigned teamAssigned(@Nonnull TeamId teamId, @Nonnull TaskId taskId) {
    return new TeamAssigned(randomId(), Instant.now(), teamId, taskId);
  }

  public static @Nonnull TeamDiscoverabilityChanged teamDiscoverabilityChanged(
      @Nonnull TeamId teamId, boolean discoverable) {
    return new TeamDiscoverabilityChanged(randomId(), Instant.now(), teamId, discoverable);
  }
}
