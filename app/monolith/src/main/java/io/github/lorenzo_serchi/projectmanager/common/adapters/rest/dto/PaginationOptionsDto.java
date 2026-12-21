/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validate;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

// FIXME [api] constraint violations appear as "field": "paginationRequest.cursor" instead of
//  "field": "cursor" (leaks internal structure of DTOs)
@Schema(name = "PaginationOptions", description = "Options for paginating results.")
public record PaginationOptionsDto(
    // The regexp ensures the cursor is base64url encoded (as per RFC 4648 "Base 64 Encoding with
    // URL and Filename Safe Alphabet").
    @QueryParam("cursor")
        @Parameter(description = "Cursor to resume pagination from.")
        @Pattern(
            regexp = "^(?:[A-Za-z0-9-_]{4})*(?:[A-Za-z0-9-_]{3}=|[A-Za-z0-9-_]{2}==)?$",
            message = "{common.pagination.cursor.invalid}")
        @Nullable
        String cursor,
    @QueryParam("direction")
        @Parameter(description = "Direction in which to fetch the next page.")
        @DefaultValue(value = DEFAULT_CURSOR_DIRECTION_STRING)
        CursorDirectionDto cursorDirection,
    @QueryParam(LIMIT_KEY)
        @Parameter(description = "Limit for the number of results.")
        @DefaultValue(DEFAULT_LIMIT_STRING)
        @PositiveOrZero(message = "{common.pagination.limit.non_negative}")
        @Max(value = QueryRepository.MAX_LIMIT, message = "{common.pagination.limit.too_big}")
        Integer limit) {

  public static final String LIMIT_KEY = "limit";
  private static final String DEFAULT_CURSOR_DIRECTION_STRING = "NEXT";
  private static final String DEFAULT_LIMIT_STRING = "20";

  static {
    Validate.that(Integer.parseInt(DEFAULT_LIMIT_STRING), "DEFAULT_LIMIT")
        .isBetweenInclusive(0, QueryRepository.MAX_LIMIT)
        .get();
  }

  @Schema(
      name = "CursorDirection",
      description =
          """
          Direction in which to fetch the next page. Values:
          • next - Next page.
          • prev - Previous page.""")
  public enum CursorDirectionDto {
    NEXT,
    PREV
  }
}
