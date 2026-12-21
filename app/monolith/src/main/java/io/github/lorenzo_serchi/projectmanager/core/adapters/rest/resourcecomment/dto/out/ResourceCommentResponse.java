/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.out;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.out.ResourceCommentCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record ResourceCommentResponse(
    @Schema(description = "The resource comment representation.", required = true) @NotNull @Valid
        ResourceCommentDto resourceComment,
    @Schema(
            description = "Actions the current user is able to perform on the comment.",
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        @Valid
        ResourceCommentCapabilitiesDto capabilities) {}
