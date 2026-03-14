/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.inbox.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.core.adapters.rest.inbox.dto.UpdateSortRuleDto.UpdateSortFieldDto;
import org.codeberg.lorenzosm.core.application.dto.update.out.UpdateTypeDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "UpdatesQuery", description = "Query to fetch updates in an inbox.")
public record ListUpdatesRequest(

    @QueryParam("type")
    @Schema(description = "Whether updates must have the given type.")
    @Nullable UpdateTypeDto type,

    @QueryParam("seen")
    @Schema(description = "Whether updates must be marked as seen.")
    @Nullable Boolean seen,

    @QueryParam("created_after")
    @Schema(description = "Date (inclusive) after which the updates must have occurred.")
    @Nullable Instant createdAfterOrAt,

    @QueryParam("created_before")
    @Schema(description = "Date (exclusive) before which the updates must have occurred.")
    @Nullable Instant createdBefore,

    @QueryParam("sort")
    @Schema(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.",
        defaultValue = "created_at:desc")
    @Nonnull List<UpdateSortRuleDto> sortRules,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {

  public ListUpdatesRequest {
    sortRules.addFirst(new UpdateSortRuleDto(UpdateSortFieldDto.CREATED_AT, SortDirectionDto.DESC));
  }
}
