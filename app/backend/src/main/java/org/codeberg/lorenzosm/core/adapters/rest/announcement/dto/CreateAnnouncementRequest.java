/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.announcement.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementMessage;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AnnouncementCreation",
    description = "Payload to create an announcement in a space.")
public record CreateAnnouncementRequest(

    @Schema(description = "Identifier of the space to create the announcement in.", required = true)
    @NotBlank(message = "{announcement.create.space_id.blank}")
    @Nonnull String spaceId,

    @Schema(description = "Title of the announcement.", required = true)
    @NotBlank(message = "{announcement.create.title.blank}")
    @Size(
        max = AnnouncementTitle.MAX_TEXT_LENGTH,
        message = "{announcement.create.title.too_long}")
    @Nonnull String title,

    @Schema(description = "Message of the announcement.", required = true)
    @NotBlank(message = "{announcement.create.message.blank}")
    @Size(
        max = AnnouncementMessage.MAX_TEXT_LENGTH,
        message = "{announcement.create.message.too_long}")
    @Nonnull String message) {}
