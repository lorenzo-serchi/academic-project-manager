/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.InboxEntryDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.InboxEntryEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update;

@ApplicationScoped
public class InboxEntryMapper {

  private final UpdatePayloadMapper updatePayloadMapper;
  private final UpdateTypeMapper updateTypeMapper;
  private final PageMapper pageMapper;

  @Inject
  InboxEntryMapper(
      @Nonnull UpdatePayloadMapper updatePayloadMapper,
      @Nonnull UpdateTypeMapper updateTypeMapper,
      @Nonnull PageMapper pageMapper) {
    this.updatePayloadMapper = updatePayloadMapper;
    this.updateTypeMapper = updateTypeMapper;
    this.pageMapper = pageMapper;
  }

  /**
   * <strong>Performance note</strong>: the {@code inboxEntry} is expected to be loaded with its
   * {@code update}.
   */
  public @Nonnull InboxEntryDto toAppDto(@Nonnull InboxEntry inboxEntry) {
    final Update update = inboxEntry.getUpdate();
    return InboxEntryDto.newBuilder()
        .id(update.getUpdateId().toString())
        .seen(inboxEntry.isSeen())
        .createdAt(update.getCreatedAt())
        .type(updateTypeMapper.toDto(update.getType()))
        .payload(updatePayloadMapper.toDto(update.getPayload()))
        .build();
  }

  public @Nonnull CursoredPageDto<InboxEntryDto> toAppPageDto(
      @Nonnull CursoredPage<InboxEntryEntityDto> entityDtos) {
    return pageMapper.toAppDto(entityDtos, this::doToAppDto);
  }

  public @Nonnull InboxEntryDto toAppDto(@Nonnull InboxEntryEntityDto entityDto) {
    return doToAppDto(entityDto);
  }

  private @Nonnull InboxEntryDto doToAppDto(@Nonnull InboxEntryEntityDto entityDto) {
    return InboxEntryDto.newBuilder()
        .id(entityDto.updateId().toString())
        .seen(entityDto.seen())
        .createdAt(entityDto.createdAt())
        .type(updateTypeMapper.toDto(entityDto.type()))
        .payload(updatePayloadMapper.toDto(entityDto.payload()))
        .build();
  }
}
