/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class SpaceMemberCreated extends SpaceMemberEvent {

  private final SpaceId spaceId;
  private final SpaceName spaceName;
  private final SpaceRole role;
  private final UserId userId;

  SpaceMemberCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull SpaceMemberId aggregateId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull SpaceRole role,
      @Nonnull UserId userId) {
    super(id, timestamp, aggregateId);
    this.spaceId = spaceId;
    this.spaceName = spaceName;
    this.role = role;
    this.userId = userId;
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public SpaceName spaceName() {
    return spaceName;
  }

  public @Nonnull SpaceRole role() {
    return role;
  }

  public @Nonnull UserId userId() {
    return userId;
  }
}
