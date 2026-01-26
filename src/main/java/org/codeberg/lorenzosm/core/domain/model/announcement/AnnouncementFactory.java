/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.announcement;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

public final class AnnouncementFactory extends DomainModelFactory {

  private AnnouncementFactory() {}

  public static @Nonnull Announcement initializeAnnouncement(
      @Nonnull Space space,
      @Nonnull AnnouncementTitle title,
      @Nonnull AnnouncementMessage message) {
    return Announcement.of(AnnouncementId.of(randomId()), space, title, message);
  }
}
