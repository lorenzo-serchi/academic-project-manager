/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query;

import jakarta.ws.rs.QueryParam;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.SpaceStatisticCategoryDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record SpaceStatisticsFetchRequest(
    @QueryParam("category_in")
        @Parameter(description = "Categories of statistics to include in the response.")
        Set<SpaceStatisticCategoryDto> categoriesToInclude) {}
