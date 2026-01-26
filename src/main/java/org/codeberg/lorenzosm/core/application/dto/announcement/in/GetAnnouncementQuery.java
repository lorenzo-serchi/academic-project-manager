/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.announcement.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;

public record GetAnnouncementQuery(@Nonnull AnnouncementId announcementId) {

  public GetAnnouncementQuery {
    Objects.requireNonNull(announcementId);
  }
}
