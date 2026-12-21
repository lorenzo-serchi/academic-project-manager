/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpacesCursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record SpacesResponse(
    @Schema(description = "The page of spaces.", implementation = SpacesCursoredPageDto.class)
        @JsonProperty(SPACES_PAGE_KEY)
        @NotNull
        CursoredPageDto<@Valid SpaceDto> spacesPage,
    @Schema(
            description = "Actions the current user is able to perform with respect to spaces.",
            readOnly = true)
        @Valid
        @NotNull
        SpacesCapabilitiesDto capabilities) {

  public static final String SPACES_PAGE_KEY = "spacesPage";
}
