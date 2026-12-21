/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record LabelCapabilities<C extends Capability<?>>(
    @Nonnull C canChangeName,
    @Nonnull C canChangeDescription,
    @Nonnull C canChangeColor,
    @Nonnull C canAddChildren,
    @Nonnull C canTombstone) {

  public LabelCapabilities {
    Objects.requireNonNull(canChangeName);
    Objects.requireNonNull(canChangeDescription);
    Objects.requireNonNull(canChangeColor);
    Objects.requireNonNull(canAddChildren);
    Objects.requireNonNull(canTombstone);
  }
}
