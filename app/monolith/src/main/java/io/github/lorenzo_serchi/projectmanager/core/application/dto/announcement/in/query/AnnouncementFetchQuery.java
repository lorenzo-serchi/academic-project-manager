/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;

public record AnnouncementFetchQuery(
    @Nonnull AnnouncementIdExt announcementId, @Nonnull AnnouncementFetchOptions fetchOptions) {

  public AnnouncementFetchQuery {
    Objects.requireNonNull(announcementId);
    Objects.requireNonNull(fetchOptions);
  }
}
