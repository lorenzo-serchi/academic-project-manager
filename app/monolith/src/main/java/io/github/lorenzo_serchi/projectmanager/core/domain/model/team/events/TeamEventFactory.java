/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;

public final class TeamEventFactory extends DomainEventFactory {

  private TeamEventFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance note</strong>: {@code team} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull TeamCreated teamCreated(@Nonnull Team team, @Nonnull Instant timestamp) {
    return new TeamCreated(
        randomId(), timestamp, team.getTeamId(), team.getSpace().getSpaceId(), team.isVerified());
  }

  public static @Nonnull TeamVerified teamVerified(@Nonnull Team team, @Nonnull Instant timestamp) {
    return new TeamVerified(randomId(), timestamp, team.getTeamId(), team.getLeaderUserId());
  }

  public static @Nonnull TeamDiscoverabilityChanged teamDiscoverabilityChanged(
      @Nonnull Team team, @Nonnull Instant timestamp) {
    return new TeamDiscoverabilityChanged(
        randomId(), timestamp, team.getTeamId(), team.isDiscoverable());
  }

  public static @Nonnull TeamTombstoned teamTombstoned(
      @Nonnull Team team, @Nonnull Instant timestamp) {
    return new TeamTombstoned(randomId(), timestamp, team.getTeamId(), team.getStatus());
  }
}
