/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest.CursorDirectionDto;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination.CursorDirection;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.common.util.pagination.Cursor;

@Dependent
public class PaginationRequestMapper {

  private final CursorMapper cursorMapper;

  @Inject
  public PaginationRequestMapper(@Nonnull CursorMapper cursorMapper) {
    this.cursorMapper = cursorMapper;
  }

  public Pagination toQuery(@Nonnull PaginationRequest request) {
    var query = Pagination.newBuilder(toDomain(request.cursorDirection())).limit(request.limit());

    if (request.cursor() != null) {
      try {
        final Cursor cursor = cursorMapper.fromBase64UrlString(request.cursor());
        query.cursor(cursor);
      } catch (IllegalArgumentException e) {
        throw new BadRequestException();
      }
    }

    return query.build();
  }

  private @Nonnull CursorDirection toDomain(@Nonnull CursorDirectionDto cursorDirectionDto) {
    return switch (cursorDirectionDto) {
      case NEXT -> CursorDirection.NEXT;
      case PREV -> CursorDirection.PREV;
    };
  }
}
