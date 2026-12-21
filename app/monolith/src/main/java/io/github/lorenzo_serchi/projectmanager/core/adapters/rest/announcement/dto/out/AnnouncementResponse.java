/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.out;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record AnnouncementResponse(
    @Schema(description = "The announcement representation.") @NotNull @Valid
        AnnouncementDto announcement,
    @Schema(
            description = "Actions the current user is able to perform on the announcement.",
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        @Valid
        AnnouncementCapabilitiesDto capabilities) {}
