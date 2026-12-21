/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record ResourceCommentListRequest(
    @QueryParam("resource_id")
        @Parameter(description = "Identifier of the resource that the comments belong to.")
        @Nullable
        String resourceId,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the comments. Latest value is chosen for a sort field,"
                    + " if multiple exist. Order of application is also determined by the latest "
                    + " occurrence.")
        List<ResourceCommentSortRuleDto> sortRules,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
