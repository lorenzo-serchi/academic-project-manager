/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record AssignmentListRequest(
    // TODO [api] add a textSearchQuery that filters & ranks based on the task statement,
    //  participants full names, labels, etc...
    @QueryParam("space_id_in")
        @Parameter(description = "Identifiers of the spaces that the assignments must belong to.")
        Set<String> spaceIds,
    @QueryParam("advisor_in")
        @Parameter(
            description = "User identifiers of the advisors that must be advising the assignments.")
        Set<String> advisorUserIds,
    @QueryParam("active")
        @Parameter(description = "Whether the assignments must be active.")
        @Nullable
        Boolean active,
    @QueryParam("published")
        @Parameter(description = "Whether the assignments must be published.")
        @Nullable
        Boolean published,
    @QueryParam("created_after")
        @Parameter(
            description = "Date (inclusive) after which the assignments must have been created.")
        @Nullable
        Instant createdAfterOrAt,
    @QueryParam("created_before")
        @Parameter(
            description = "Date (exclusive) before which the assignments must have been created.")
        @Nullable
        Instant createdBefore,
    @QueryParam("last_active_after")
        @Parameter(
            description = "Date (inclusive) after which the assignments must have been active.")
        @Nullable
        Instant lastActiveAfterOrAt,
    @QueryParam("last_active_before")
        @Parameter(
            description = "Date (exclusive) before which the assignments must have been active.")
        @Nullable
        Instant lastActiveBefore,
    @QueryParam("score_gte")
        @Parameter(
            description =
                "The value of the score given to the assignments must be greater (or equal) than the given one.")
        @Nullable
        BigDecimal scoreGreaterThanOrEqual,
    @QueryParam("score_lt")
        @Parameter(
            description =
                "The value of the score given to the assignments must be (strictly) less than than the given one.")
        @Nullable
        BigDecimal scoreLessThan,
    @QueryParam("honors")
        @Parameter(description = "Whether the score given to the assignment must have honors.")
        @Nullable
        Boolean honors,
    @QueryParam("label_in")
        @Parameter(
            description =
                "Identifiers of the labels that the task this is an assignment of must have.")
        Set<String> labelIds,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the assignments. Latest value is chosen for a sort field, if"
                    + " multiple exist. Order of application is also determined by the latest"
                    + " occurrence.")
        List<@Valid AssignmentSortRuleDto> sortRules,
    @Valid @BeanParam AssignmentListOptionsDto listOptions,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
