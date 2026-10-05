/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.inbox.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.inbox.dto.InboxEntrySortRuleDto.InboxEntrySortFieldDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inboxentry.out.UpdateTypeDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record InboxEntryListRequest(
    @QueryParam("types") @Parameter(description = "Whether updates must have the given types.")
        Set<UpdateTypeDto> types,
    @QueryParam("seen")
        @Parameter(description = "Whether entries must be marked as seen.")
        @Nullable
        Boolean seen,
    @QueryParam("created_after")
        @Parameter(description = "Date (inclusive) after which the updates must have occurred.")
        @Nullable
        Instant createdAfterOrAt,
    @QueryParam("created_before")
        @Parameter(description = "Date (exclusive) before which the updates must have occurred.")
        @Nullable
        Instant createdBefore,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the inbox entries. Latest value is chosen for a sort"
                    + " field, if multiple exist. Order of application is also determined by the"
                    + " latest occurrence.")
        List<@Valid InboxEntrySortRuleDto> sortRules,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {

  public InboxEntryListRequest {
    sortRules.addFirst(
        new InboxEntrySortRuleDto(InboxEntrySortFieldDto.CREATED_AT, SortDirectionDto.DESC));
  }
}
