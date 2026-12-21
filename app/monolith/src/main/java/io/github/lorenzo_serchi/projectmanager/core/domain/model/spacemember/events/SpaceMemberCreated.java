/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class SpaceMemberCreated extends SpaceMemberEvent {

  private final SpaceIdExt spaceId;
  private final SpaceName spaceName;
  private final SpaceRole role;
  private final UserIdExt userId;

  SpaceMemberCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull SpaceMemberIdExt aggregateId,
      @Nonnull SpaceIdExt spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull SpaceRole role,
      @Nonnull UserIdExt userId) {
    super(id, timestamp, aggregateId);
    this.spaceId = spaceId;
    this.spaceName = spaceName;
    this.role = role;
    this.userId = userId;
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public SpaceName spaceName() {
    return spaceName;
  }

  public @Nonnull SpaceRole role() {
    return role;
  }

  public @Nonnull UserIdExt userId() {
    return userId;
  }
}
