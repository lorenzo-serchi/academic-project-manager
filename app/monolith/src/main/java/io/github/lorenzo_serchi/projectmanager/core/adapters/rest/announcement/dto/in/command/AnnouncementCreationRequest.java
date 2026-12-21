/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AnnouncementCreation",
    description = "Payload to create an announcement in a space.")
public record AnnouncementCreationRequest(
    @Schema(description = "Identifier of the space to create the announcement in.", required = true)
        @NotBlank(message = "{announcement.creation.space_id.blank}")
        String spaceId,
    @Schema(description = "Title of the announcement.", required = true)
        @NotBlank(message = "{announcement.creation.title.blank}")
        @Size(
            max = AnnouncementTitle.MAX_LENGTH,
            message = "{announcement.creation.title.too_long}")
        String title,
    @Schema(description = "Message of the announcement.", required = true)
        @NotBlank(message = "{announcement.creation.message.blank}")
        @Size(
            max = AnnouncementMessage.MAX_LENGTH,
            message = "{announcement.creation.message.too_long}")
        String message) {}
