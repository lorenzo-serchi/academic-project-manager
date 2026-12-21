/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;

public final class AnnouncementEventFactory extends DomainEventFactory {

  private AnnouncementEventFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance note</strong>: {@code announcement} is expected to be loaded with its
   * {@code space}.
   */
  public static @Nonnull AnnouncementCreated announcementCreated(
      @Nonnull Announcement announcement, @Nonnull Instant timestamp) {
    return new AnnouncementCreated(
        randomId(),
        timestamp,
        announcement.getAnnouncementId(),
        announcement.getTitle(),
        announcement.getSpace().getSpaceId(),
        announcement.getSpace().getName());
  }

  public static @Nonnull AnnouncementTombstoned announcementTombstoned(
      @Nonnull Announcement announcement, @Nonnull Instant timestamp) {
    return new AnnouncementTombstoned(randomId(), timestamp, announcement.getAnnouncementId());
  }
}
