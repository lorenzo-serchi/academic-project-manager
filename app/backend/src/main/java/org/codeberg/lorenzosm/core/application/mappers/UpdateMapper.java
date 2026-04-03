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
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateCursor;
import org.codeberg.lorenzosm.core.application.dto.update.out.UpdateDto;
import org.codeberg.lorenzosm.core.application.services.inbox.internal.UpdateEntityDto;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;

@Dependent
public class UpdateMapper extends AbstractMapperImpl<UpdateEntityDto, UpdateDto> {

  private final UpdatePayloadMapper updatePayloadMapper;
  private final UpdateTypeMapper updateTypeMapper;

  @Inject
  UpdateMapper(
      @Nonnull CursorMapper<Update, UpdateCursor> cursorMapper,
      @Nonnull UpdatePayloadMapper updatePayloadMapper,
      @Nonnull UpdateTypeMapper updateTypeMapper) {
    super(cursorMapper);
    this.updatePayloadMapper = updatePayloadMapper;
    this.updateTypeMapper = updateTypeMapper;
  }

  public @Nonnull UpdateDto toDto(@Nonnull Update update) {
    return UpdateDto.newBuilder()
        .id(update.getUpdateId().asString())
        .seen(update.isSeen())
        .createdAt(update.getCreatedAt())
        .type(updateTypeMapper.toDto(update.getType()))
        .payload(updatePayloadMapper.toDto(update.getPayload()))
        .build();
  }

  @Override
  public @Nonnull UpdateDto toListableAppDto(@Nonnull UpdateEntityDto entityDto) {
    return UpdateDto.newBuilder()
        .id(entityDto.updateId().asString())
        .seen(entityDto.seen())
        .createdAt(entityDto.createdAt())
        .type(updateTypeMapper.toDto(entityDto.type()))
        .payload(updatePayloadMapper.toDto(entityDto.payload()))
        .build();
  }
}
