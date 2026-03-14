/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementCursor;
import org.codeberg.lorenzosm.core.application.dto.announcement.out.AnnouncementDto;
import org.codeberg.lorenzosm.core.application.services.announcement.internal.AnnouncementEntityDto;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

@Dependent
public class AnnouncementMapper extends AbstractMapperImpl<AnnouncementEntityDto, AnnouncementDto> {

  @Inject
  AnnouncementMapper(@Nonnull CursorMapper<Announcement, AnnouncementCursor> cursorMapper) {
    super(cursorMapper);
  }

  public @Nonnull AnnouncementDto toAppDto(
      @Nonnull Announcement announcement, @Nonnull Space space) {
    return AnnouncementDto.newBuilder()
        .id(announcement.getAnnouncementId().asString())
        .spaceId(space.getSpaceId().asString())
        .title(announcement.getTitle().getText())
        .message(announcement.getMessage().getText())
        .createdAt(announcement.getCreatedAt())
        .modifiedAt(announcement.getModifiedAt())
        .build();
  }

  @Override
  public @Nonnull AnnouncementDto toListableAppDto(@Nonnull AnnouncementEntityDto entityDto) {
    return AnnouncementDto.newBuilder()
        .id(entityDto.announcementId().asString())
        .spaceId(entityDto.spaceId().asString())
        .title(entityDto.title().getText())
        .message(entityDto.message().getText())
        .createdAt(entityDto.createdAt())
        .modifiedAt(entityDto.modifiedAt())
        .build();
  }
}
