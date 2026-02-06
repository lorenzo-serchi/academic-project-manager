/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.request.RequestId;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class TeamVerificationRequested extends RequestEvent {

  private final TeamId teamId;
  private final SpaceId spaceId;
  private final SpaceName spaceName;
  private final RequestMessage message;

  TeamVerificationRequested(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestId aggregateId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserId requesterUserId,
      @Nonnull TeamId teamId) {
    super(id, timestamp, aggregateId, requesterUserId);
    this.teamId = teamId;
    this.spaceId = spaceId;
    this.spaceName = spaceName;
    this.message = message;
  }

  public @Nonnull TeamId teamId() {
    return teamId;
  }

  public @Nonnull SpaceId spaceId() {
    return spaceId;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }

  public @Nonnull RequestMessage message() {
    return message;
  }
}
