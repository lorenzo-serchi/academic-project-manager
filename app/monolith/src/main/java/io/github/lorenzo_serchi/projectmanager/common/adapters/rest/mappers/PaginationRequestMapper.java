/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.InternalServerErrorException;
import java.lang.reflect.InvocationTargetException;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto.CursorDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions.RestException;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.CursorMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Dependent
public class PaginationRequestMapper {

  private static final Logger log = LoggerFactory.getLogger(PaginationRequestMapper.class);
  private final CursorMapper cursorMapper;
  private final Clock clock;

  @Inject
  public PaginationRequestMapper(@Nonnull CursorMapper cursorMapper, @Nonnull Clock clock) {
    this.cursorMapper = cursorMapper;
    this.clock = clock;
  }

  public <C extends BaseCursor<?>> @Nonnull CursorPagination<C> toDomain(
      @Nonnull PaginationOptionsDto request, @Nonnull Class<C> cursorClazz) {
    final C cursor;
    if (request.cursor() != null) {
      try {
        cursor = cursorMapper.toDomain(request.cursor(), cursorClazz);
      } catch (IllegalArgumentException | JsonProcessingException e) {
        throw new BadRequestException();
      }
      if (cursor.getExpiry().isBefore(clock.instant())) {
        throw RestException.ofExpiredCursor();
      }
    } else {
      try {
        cursor = cursorClazz.getConstructor(Instant.class).newInstance(clock.instant());
      } catch (InstantiationException
          | IllegalAccessException
          | InvocationTargetException
          | NoSuchMethodException e) {
        log.error("Could not instantiate default cursor", e);
        throw new InternalServerErrorException();
      }
    }
    return CursorPagination.newBuilder(cursor)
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
