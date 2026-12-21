/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;

public final class AnnouncementCreated extends AnnouncementEvent {

  private final AnnouncementTitle title;
  private final SpaceIdExt spaceId;
  private final SpaceName spaceName;

  AnnouncementCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AnnouncementIdExt aggregateId,
      @Nonnull AnnouncementTitle title,
      @Nonnull SpaceIdExt spaceId,
      @Nonnull SpaceName spaceName) {
    super(id, timestamp, aggregateId);
    this.title = title;
    this.spaceId = spaceId;
    this.spaceName = spaceName;
  }

  public @Nonnull AnnouncementTitle title() {
    return title;
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull SpaceName spaceName() {
    return spaceName;
  }
}
