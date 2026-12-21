/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record ResourceCommentCapabilities<C extends Capability<?>>(
    @Nonnull C canChangeText, @Nonnull C canTombstone) {

  public ResourceCommentCapabilities {
    Objects.requireNonNull(canChangeText);
    Objects.requireNonNull(canTombstone);
  }
}
