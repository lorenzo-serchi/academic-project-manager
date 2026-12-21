/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public final class TeamCreated extends TeamEvent {

  private final SpaceIdExt spaceId;
  private final boolean verified;

  public TeamCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull TeamIdExt aggregateId,
      @Nonnull SpaceIdExt spaceId,
      boolean verified) {
    super(id, timestamp, aggregateId);
    this.spaceId = Objects.requireNonNull(spaceId);
    this.verified = verified;
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public boolean verified() {
    return verified;
  }
}
