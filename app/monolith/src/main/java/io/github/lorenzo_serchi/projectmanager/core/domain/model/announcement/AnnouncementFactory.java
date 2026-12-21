/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;

public final class AnnouncementFactory extends DomainModelFactory {

  private AnnouncementFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull Announcement initializeAnnouncement(
      @Nonnull Space space,
      @Nonnull AnnouncementTitle title,
      @Nonnull AnnouncementMessage message,
      @Nonnull Instant now) {
    return Announcement.of(AnnouncementIdExt.of(randomId()), space, title, message, now);
  }
}
