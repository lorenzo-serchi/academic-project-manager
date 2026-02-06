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

public final class TeamJoinRequested extends RequestEvent {

  private final TeamId teamId;
  private final boolean publishingConsent;
  private final SpaceId spaceId;
  private final SpaceName spaceName;
  private final RequestMessage message;

  TeamJoinRequested(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestId aggregateId,
      @Nonnull SpaceId spaceId,
      SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserId requesterUserId,
      @Nonnull TeamId teamId,
      boolean publishingConsent) {
    super(id, timestamp, aggregateId, requesterUserId);
    this.teamId = teamId;
    this.publishingConsent = publishingConsent;
    this.spaceId = spaceId;
    this.spaceName = spaceName;
    this.message = message;
  }

  public @Nonnull TeamId teamId() {
    return teamId;
  }

  public boolean publishingConsent() {
    return publishingConsent;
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
