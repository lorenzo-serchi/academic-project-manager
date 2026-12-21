/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.RoleDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record UserListRequest(
    @QueryParam("id_in") @Parameter(description = "Identifiers of the users.") Set<String> userIds,
    @QueryParam("full_name_contains")
        @Parameter(
            description =
                "The users's full name must contain the given substring (case-insensitive).")
        @Nullable
        String fullNameContains,
    @QueryParam("first_name")
        @Parameter(
            description = "The users's first name must match the given string (case-insensitive).")
        @Nullable
        String firstName,
    @QueryParam("last_name")
        @Parameter(
            description = "The users's last name must match the given string (case-insensitive).")
        @Nullable
        String lastName,
    @QueryParam("email_verified")
        @Parameter(description = "Determines if the users must have a verified email address.")
        @Nullable
        Boolean emailVerified,
    @QueryParam("created_after")
        @Parameter(description = "Date (inclusive) after which the users must have been created.")
        @Nullable
        Instant createdAfterOrAt,
    @QueryParam("created_before")
        @Parameter(description = "Date (exclusive) before which the users must have been created.")
        @Nullable
        Instant createdBefore,
    @QueryParam("role") @Parameter(description = "Role that the user must possess.") @Nullable
        RoleDto role,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the users. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<@Valid UserSortRuleDto> sortRules,
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each user. By default, none are included.")
        Set<UserListOptionalFieldDto> fieldsToInclude,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
