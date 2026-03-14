/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.assignment.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "AssignmentsQuery", description = "Query to list assignments.")
public record ListAssignmentsRequest(

    @QueryParam("space_id_in")
    @Parameter(description = "Identifiers of the spaces that the assignments must belong to.")
    @Nonnull Set<String> spaceIds,

    @QueryParam("advisor_in")
    @Parameter(
        description = "User identifiers of the advisors that must be advising the assignments.")
    @Nonnull Set<String> advisorUserIds,

    @QueryParam("published")
    @Parameter(description = "Whether the assignments must be published.")
    @Nullable Boolean published,

    @QueryParam("created_after")
    @Parameter(
        description = "Date (inclusive) after which the assignments must have been created.")
    @Nullable Instant createdAfterOrAt,

    @QueryParam("created_before")
    @Parameter(
        description = "Date (exclusive) before which the assignments must have been created.")
    @Nullable Instant createdBefore,

    @QueryParam("last_active_after")
    @Parameter(
        description = "Date (inclusive) after which the assignments must have been active.")
    @Nullable Instant lastActiveAfterOrAt,

    @QueryParam("last_active_before")
    @Parameter(
        description = "Date (exclusive) before which the assignments must have been active.")
    @Nullable Instant lastActiveBefore,

    @QueryParam("score_gte")
    @Parameter(
        description =
            "The value of the score given to the assignments must be greater (or equal) than the given one.")
    @Nullable BigDecimal scoreGreaterThanOrEqual,

    @QueryParam("score_lt")
    @Parameter(
        description =
            "The value of the score given to the assignments must be (strictly) less than than the given one.")
    @Nullable BigDecimal scoreLessThan,

    @QueryParam("honors")
    @Parameter(description = "Whether the score given to the assignment must have honors.")
    @Nullable Boolean honors,

    @QueryParam("label_in")
    @Parameter(
        description =
            "Identifiers of the labels that the task this is an assignment of must have.")
    @Nonnull Set<String> labelIds,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<AssignmentSortRuleDto> sortRules,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
