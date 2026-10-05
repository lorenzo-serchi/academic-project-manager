/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.command.AnnouncementCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.command.AnnouncementUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.out.AnnouncementDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementIdExt;

public interface AnnouncementService extends ApplicationService<Announcement> {

  @Nonnull
  AnnouncementDto createAnnouncement(
      @Nonnull AnnouncementCreationCommand creationCmd,
      @Nonnull AnnouncementFetchOptions fetchOptions);

  @Nonnull
  AnnouncementDto updateAnnouncement(
      @Nonnull AnnouncementUpdateCommand updateCmd, @Nonnull AnnouncementFetchOptions fetchOptions);

  void tombstoneAnnouncement(@Nonnull AnnouncementIdExt announcementId);

  @Nonnull
  AnnouncementDto getAnnouncement(@Nonnull AnnouncementFetchQuery query);

  @Nonnull
  CursoredPageDto<AnnouncementDto> listAnnouncements(@Nonnull AnnouncementListQuery query);
}
