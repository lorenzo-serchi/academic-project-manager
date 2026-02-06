/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.announcement.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.DomainEventFactory;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementTitle;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;

public final class AnnouncementEventFactory extends DomainEventFactory {

  private AnnouncementEventFactory() {}

  public static @Nonnull AnnouncementCreated announcementCreated(
      @Nonnull AnnouncementId announcementId,
      @Nonnull AnnouncementTitle title,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName) {
    return new AnnouncementCreated(
        randomId(), Instant.now(), announcementId, title, spaceId, spaceName);
  }
}
