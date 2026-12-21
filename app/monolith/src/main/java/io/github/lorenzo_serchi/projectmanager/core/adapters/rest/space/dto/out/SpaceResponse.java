/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.capabilities.SpaceCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record SpaceResponse(
    @Schema(description = "The space representation.") @JsonProperty(SPACE_KEY) @NotNull @Valid
        SpaceDto space,
    @Schema(
            description = "Actions the current user is able to perform on the space.",
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        @Valid
        SpaceCapabilitiesDto capabilities) {

  public static final String SPACE_KEY = "space";
}
