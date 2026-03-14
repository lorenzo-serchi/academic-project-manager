/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.announcement.in;

import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;

public final class AnnouncementCursor extends BaseCursor<Announcement> {

  private Instant createdAt;

  public AnnouncementCursor() {}

  public AnnouncementCursor(long id, @Nullable Instant createdAt) {
    super(id);
    this.createdAt = createdAt;
  }

  public @Nullable Instant getCreatedAt() {
    return createdAt;
  }
}
