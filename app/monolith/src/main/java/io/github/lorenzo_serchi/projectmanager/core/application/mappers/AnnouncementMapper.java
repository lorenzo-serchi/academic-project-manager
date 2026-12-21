/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.AnnouncementEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;

@ApplicationScoped
public class AnnouncementMapper {

  private final PageMapper pageMapper;

  @Inject
  public AnnouncementMapper(@Nonnull PageMapper pageMapper) {
    this.pageMapper = pageMapper;
  }

  /**
   * Map the provided {@code announcement} to an {@code AnnouncementDto} with fields set based on
   * {@code fieldsToInclude}.
   *
   * <p><strong>Performance notes</strong>: the assignment is expected to be loaded with its {@code
   * space}.
   *
   * @throws NullPointerException if {@code domainCapabilities} is {@code null} and {@link
   *     AnnouncementFetchOptionalField#CAPABILITIES CAPABILITIES} is in {@code fieldsToInclude}
   */
  public @Nonnull AnnouncementDto toAppDto(
      @Nonnull Announcement announcement,
      @Nullable AnnouncementCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<AnnouncementFetchOptionalField> fieldsToInclude) {
    final var announcementDto = toAppDtoBuilder(announcement);
    for (AnnouncementFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case CAPABILITIES ->
                announcementDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return announcementDto.build();
  }

  public @Nonnull CursoredPageDto<AnnouncementDto> toAppPageDto(
      @Nonnull CursoredPage<AnnouncementEntityDto> entityDtos) {
    return pageMapper.toAppDto(entityDtos, this::doToAppDto);
  }

  public @Nonnull AnnouncementDto toAppDto(@Nonnull AnnouncementEntityDto entityDto) {
    return doToAppDto(entityDto);
  }

  private @Nonnull AnnouncementDto doToAppDto(@Nonnull AnnouncementEntityDto entityDto) {
    return AnnouncementDto.newBuilder()
        .id(entityDto.announcementId().toString())
        .spaceId(entityDto.spaceId().toString())
        .title(entityDto.title().getText())
        .message(entityDto.message().getText())
        .createdAt(entityDto.createdAt())
        .modifiedAt(entityDto.modifiedAt())
        .build();
  }

  /**
   * Map the provided {@code announcement} to an {@code AnnouncementDto.Builder} with non-optional
   * fields set.
   */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull Announcement announcement) {
    return AnnouncementDto.newBuilder()
        .id(announcement.getAnnouncementId().toString())
        .spaceId(announcement.getSpace().getSpaceId().toString())
        .title(announcement.getTitle().getText())
        .message(announcement.getMessage().getText())
        .createdAt(announcement.getCreatedAt())
        .modifiedAt(announcement.getModifiedAt());
  }
}
