/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

// FIXME constraint violations appear as "field": "paginationRequest.cursor"
// instead of "field": "cursor"
@Schema(name = "Pagination", description = "Parameters for paginating results.")
public record PaginationRequest(

    /* The regexp ensures the cursor is base64url encoded (as per RFC 4648 "
     * Base 64 Encoding with URL and Filename Safe Alphabet").
     */
    @QueryParam("cursor")
    @Parameter(description = "Cursor to resume pagination from.")
    @Pattern(
        regexp = "^(?:[A-Za-z0-9-_]{4})*(?:[A-Za-z0-9-_]{3}=|[A-Za-z0-9-_]{2}==)?$",
        message = "{common.pagination.cursor.invalid}")
    @Nullable String cursor,

    @QueryParam("direction")
    @Parameter(description = "Direction in which to fetch the next page.")
    @DefaultValue(value = "NEXT")
    @Nonnull CursorDirectionDto cursorDirection,

    @QueryParam("limit")
    @Parameter(description = "Limit for the number of results.")
    @DefaultValue("20")
    @PositiveOrZero(message = "{common.pagination.limit.non_negative}")
    @Max(value = Pagination.MAX_LIMIT, message = "{common.pagination.limit.too_big}")
    @Nonnull Long limit) {

  @Schema(
      name = "CursorDirection",
      description = """
        Direction in which to fetch the next page. Values:
        \n• next - Next page.
        \n• prev - Previous page.""")
  public enum CursorDirectionDto {
    NEXT,
    PREV;

    @JsonCreator
    public static CursorDirectionDto fromJson(String s) {
      return s == null ? null : CursorDirectionDto.valueOf(s.toUpperCase());
    }

    @JsonValue
    public String toJson() {
      return name().toLowerCase();
    }
  }

  public PaginationRequest {
    if (limit == null) {
      limit = Pagination.DEFAULT_LIMIT;
    }
    if(cursorDirection == null){
      cursorDirection = CursorDirectionDto.NEXT;
    }
  }
}
