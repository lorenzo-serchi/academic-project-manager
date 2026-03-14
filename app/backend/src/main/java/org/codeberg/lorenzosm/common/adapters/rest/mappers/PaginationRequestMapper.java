/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.InternalServerErrorException;
import java.lang.reflect.InvocationTargetException;
import java.time.Instant;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest.CursorDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.exceptions.RestException;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination.CursorDirection;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Dependent
public class PaginationRequestMapper<E extends AbstractBaseEntity, C extends BaseCursor<E>> {

  private static final Logger log = LoggerFactory.getLogger(PaginationRequestMapper.class);
  private final CursorMapper<E, C> cursorMapper;

  @Inject
  public PaginationRequestMapper(@Nonnull CursorMapper<E, C> cursorMapper) {
    this.cursorMapper = cursorMapper;
  }

  public @Nonnull Pagination<E, C> toQuery(
      @Nonnull PaginationRequest request, @Nonnull Class<C> cursorClazz) {
    final C cursor;
    if (request.cursor() != null) {
      try {
        cursor = cursorMapper.fromBase64UrlString(request.cursor(), cursorClazz);
      } catch (IllegalArgumentException | JsonProcessingException e) {
        throw new BadRequestException();
      }
      if (cursor.getExpiry().isBefore(Instant.now())) {
        throw RestException.ofExpiredCursor();
      }
    } else {
      try {
        cursor = cursorClazz.getConstructor().newInstance();
      } catch (InstantiationException
          | IllegalAccessException
          | InvocationTargetException
          | NoSuchMethodException e) {
        log.error("Could not instantiate default cursor", e);
        throw new InternalServerErrorException();
      }
    }
    return Pagination.newBuilder(cursor)
        .cursorDirection(toDomain(request.cursorDirection()))
        .limit(request.limit())
        .build();
  }

  private @Nonnull CursorDirection toDomain(@Nonnull CursorDirectionDto cursorDirectionDto) {
    return switch (cursorDirectionDto) {
      case NEXT -> CursorDirection.NEXT;
      case PREV -> CursorDirection.PREV;
    };
  }
}
