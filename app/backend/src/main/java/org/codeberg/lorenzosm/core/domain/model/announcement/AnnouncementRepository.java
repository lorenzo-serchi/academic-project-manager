/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.announcement;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;

public interface AnnouncementRepository extends BaseRepository<Announcement> {

  Optional<Announcement> findById(
      @Nonnull AnnouncementId announcementId,
      @Nonnull EntityLoadStrategy<Announcement> loadStrategy);
}
