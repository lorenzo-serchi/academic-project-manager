/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record AnnouncementCapabilities<C extends Capability<?>>(
    @Nonnull C canChangeTitle, @Nonnull C canChangeMessage, @Nonnull C canTombstone) {

  public AnnouncementCapabilities {
    Objects.requireNonNull(canChangeTitle);
    Objects.requireNonNull(canChangeMessage);
    Objects.requireNonNull(canTombstone);
  }
}
