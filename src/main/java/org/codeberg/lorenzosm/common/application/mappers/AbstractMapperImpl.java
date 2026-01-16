/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import java.util.List;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.util.pagination.Cursor;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;

public abstract class AbstractMapperImpl<E extends EntityDto, A extends ApplicationDto>
    implements Mapper<E, A> {

  protected final CursorMapper cursorMapper;

  @Inject
  protected AbstractMapperImpl(@Nonnull CursorMapper cursorMapper) {
    this.cursorMapper = cursorMapper;
  }

  @Override
  public @Nonnull CursoredPageDto<A> toListableAppDto(@Nonnull CursoredPage<E> entityDtos) {
    List<A> dtos = entityDtos.getData().stream().map(this::toListableAppDto).toList();

    var cursoredPageDto = CursoredPageDto.<A>newBuilder().data(dtos);

    Cursor prevCursor = entityDtos.prevCursor();
    if (prevCursor != null) {
      cursoredPageDto.prevCursor(cursorMapper.toBase64UrlString(prevCursor));
    }

    Cursor nextCursor = entityDtos.nextCursor();
    if (nextCursor != null) {
      cursoredPageDto.nextCursor(cursorMapper.toBase64UrlString(nextCursor));
    }

    return cursoredPageDto.build();
  }
}
