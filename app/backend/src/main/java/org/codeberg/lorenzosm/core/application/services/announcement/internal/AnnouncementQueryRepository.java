/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.announcement.internal;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementCursor;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;

public interface AnnouncementQueryRepository extends QueryRepository<Announcement> {

  @Nonnull
  CursoredPage<AnnouncementEntityDto> findAll(
      @Nonnull Query<Announcement, AnnouncementCursor> query);
}
