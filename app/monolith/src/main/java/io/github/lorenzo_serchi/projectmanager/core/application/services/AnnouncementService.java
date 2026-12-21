/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;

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
