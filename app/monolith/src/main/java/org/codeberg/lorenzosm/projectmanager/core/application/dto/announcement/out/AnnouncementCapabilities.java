/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.Capability;

public record AnnouncementCapabilities<C extends Capability<?>>(
    @Nonnull C canChangeTitle, @Nonnull C canChangeMessage, @Nonnull C canTombstone) {

  public AnnouncementCapabilities {
    Objects.requireNonNull(canChangeTitle);
    Objects.requireNonNull(canChangeMessage);
    Objects.requireNonNull(canTombstone);
  }
}
