/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record AnnouncementFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the announcement.", required = true)
        String announcementId,
    @Valid @BeanParam AnnouncementFetchOptionsDto fetchOptions) {

  public static @Nonnull AnnouncementFetchRequest ofDefault(@Nonnull String announcementId) {
    return new AnnouncementFetchRequest(announcementId, AnnouncementFetchOptionsDto.ofDefault());
  }
}
