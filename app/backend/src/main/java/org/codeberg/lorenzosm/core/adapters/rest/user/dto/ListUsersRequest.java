/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.user.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.dto.PaginationRequest;
import org.codeberg.lorenzosm.core.application.dto.user.out.RoleDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "UsersQuery", description = "Query to list users.")
public record ListUsersRequest(

    @QueryParam("ids")
    @Parameter(description = "Identifiers of the users.")
    @Nonnull Set<String> userIds,

    @QueryParam("name_contains")
    @Parameter(
        description =
            "The users's full name must contain the given substring (case-insensitive).")
    @Nullable String fullNameContains,

    @QueryParam("first_name")
    @Parameter(description = "The users's first name must match (case-insensitive).")
    @Nullable String firstName,

    @QueryParam("last_name")
    @Parameter(description = "The users's last name must match (case-insensitive).")
    @Nullable String lastName,

    @QueryParam("email_verified")
    @Parameter(description = "Determines if the users must have a verified email address.")
    @Nullable Boolean emailVerified,

    @QueryParam("created_after")
    @Parameter(description = "Date (inclusive) after which the users must have been created.")
    @Nullable Instant createdAfterOrAt,

    @QueryParam("created_before")
    @Parameter(description = "Date (exclusive) before which the users must have been created.")
    @Nullable Instant createdBefore,

    @QueryParam("role")
    @Parameter(description = "Role that the user must possess.")
    @Nullable RoleDto role,

    @QueryParam("sort")
    @Parameter(
        description =
            "Sorting rules to apply to the data. Latest value is chosen for a "
                + "sort field, if multiple exist. Order of application is also determined by the latest "
                + "occurrence.")
    @Nonnull List<UserSortRuleDto> sortRules,

    @Valid
    @BeanParam
    @Nonnull PaginationRequest paginationRequest) {}
