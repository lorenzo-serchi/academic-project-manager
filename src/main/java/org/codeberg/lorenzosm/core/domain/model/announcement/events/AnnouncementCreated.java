/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.announcement.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementTitle;

public final class AnnouncementCreated extends AnnouncementEvent {

  private final AnnouncementTitle title;

  public AnnouncementCreated(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AnnouncementId aggregateId,
      @Nonnull AnnouncementTitle title) {
    super(id, timestamp, aggregateId);
    this.title = title;
  }

  public @Nonnull AnnouncementTitle title() {
    return title;
  }
}
