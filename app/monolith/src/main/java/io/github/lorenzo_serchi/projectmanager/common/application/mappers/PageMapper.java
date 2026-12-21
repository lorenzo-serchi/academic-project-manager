/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.function.Function;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;

@ApplicationScoped
public class PageMapper {

  private final CursorMapper cursorMapper;

  @Inject
  public PageMapper(@Nonnull CursorMapper cursorMapper) {
    this.cursorMapper = cursorMapper;
  }

  public <E extends EntityDto, A extends ApplicationDto> @Nonnull CursoredPageDto<A> toAppDto(
      @Nonnull CursoredPage<E> page, @Nonnull Function<E, A> mapper) {
    return CursoredPageDto.<A>newBuilder()
        .items(page.stream().map(mapper).toList())
        .nextCursor(page.nextCursor() != null ? cursorMapper.toDto(page.nextCursor()) : null)
        .build();
  }
}
