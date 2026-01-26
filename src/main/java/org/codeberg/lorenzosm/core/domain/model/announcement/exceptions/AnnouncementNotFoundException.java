/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.announcement.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementId;

// FIXME: [Clean Architecture] put in AnnouncementException. This exists solely to aid the Rest
// layer
// (maps to 404).
public class AnnouncementNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "announcement.not_found";

  public AnnouncementNotFoundException(@Nonnull String announcementId) {
    super(MESSAGE_ID, announcementId);
  }

  public AnnouncementNotFoundException(@Nonnull AnnouncementId announcementId) {
    super(MESSAGE_ID, announcementId.asString());
  }
}
