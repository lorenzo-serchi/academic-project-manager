/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.dto;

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
@Schema(description = "Request to paginate results.")
public record PaginationRequest(
    /* The regexp ensures the cursor is base64url encoded (as per RFC 4648 "
     * Base 64 Encoding with URL and Filename Safe Alphabet").
     */
    @QueryParam("cursor")
    @Parameter(description = "Cursor to resume pagination from.")
    @Pattern(
        regexp = "^(?:[A-Za-z0-9-_]{4})*(?:[A-Za-z0-9-_]{3}=|[A-Za-z0-9-_]{2}==)$",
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

  //FIXME [before-git] check if case insensitive
  @Schema(
      name = "CursorDirection",
      description = """
        Direction in which to fetch the next page. Values (case-sensitive):
        \n• NEXT - Next page.
        \n• PREV - Previous page.""")
  public enum CursorDirectionDto {
    NEXT,
    PREV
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
