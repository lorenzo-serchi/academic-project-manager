/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.common.util.Cursor;

@Dependent
public class PaginationRequestMapper {

  private final CursorMapper cursorMapper;

  @Inject
  public PaginationRequestMapper(@Nonnull CursorMapper cursorMapper) {
    this.cursorMapper = cursorMapper;
  }

  public Pagination toQuery(@Nonnull PaginationRequest request) {
    var query = Pagination.newBuilder().limit(request.limit());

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
}
