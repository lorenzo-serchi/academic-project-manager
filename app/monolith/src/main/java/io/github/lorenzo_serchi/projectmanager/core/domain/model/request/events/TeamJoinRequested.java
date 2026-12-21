/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class TeamJoinRequested extends RequestEvent {

  private final TeamIdExt teamId;
  private final boolean publishingConsent;
  private final SpaceIdExt spaceId;
  private final SpaceName spaceName;
  private final RequestMessage message;

  TeamJoinRequested(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull RequestIdExt aggregateId,
      @Nonnull SpaceIdExt spaceId,
      SpaceName spaceName,
      @Nonnull RequestMessage message,
      @Nonnull UserIdExt requesterUserId,
      @Nonnull TeamIdExt teamId,
      boolean publishingConsent) {
    super(id, timestamp, aggregateId, requesterUserId);
    this.teamId = teamId;
    this.publishingConsent = publishingConsent;
    this.spaceId = spaceId;
    this.spaceName = spaceName;
    this.message = message;
  }

  public @Nonnull TeamIdExt teamId() {
    return teamId;
  }

  public boolean publishingConsent() {
    return publishingConsent;
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }

  public @Nonnull RequestMessage message() {
    return message;
  }
}
