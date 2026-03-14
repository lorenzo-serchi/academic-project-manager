/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.announcement;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementCursor;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.CreateAnnouncementCommand;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.GetAnnouncementQuery;
import org.codeberg.lorenzosm.core.application.dto.announcement.out.AnnouncementDto;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;

public interface AnnouncementService extends ApplicationService<Announcement> {

  @Nonnull
  AnnouncementDto createAnnouncement(@Nonnull CreateAnnouncementCommand createCommand);

  @Nonnull
  AnnouncementDto getAnnouncement(@Nonnull GetAnnouncementQuery query);

  @Nonnull
  CursoredPageDto<AnnouncementDto> listAnnouncements(
      @Nonnull Query<Announcement, AnnouncementCursor> query);
}
