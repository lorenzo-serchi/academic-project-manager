/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.announcement.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "AnnouncementQuery", description = "Query to fetch an announcement.")
public record GetAnnouncementRequest(

    @PathParam("id")
    @Parameter(description = "Identifier of the announcement.", required = true)
    @NotEmpty(message = "{announcement.get.announcement_id.blank}")
    @Nonnull String announcementId) {}
