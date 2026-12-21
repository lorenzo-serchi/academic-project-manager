/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record RequestCapabilities<C extends Capability<?>>(
    @Nonnull C canAccept, @Nonnull C canDeny) {

  public RequestCapabilities {
    Objects.requireNonNull(canAccept);
    Objects.requireNonNull(canDeny);
  }
}
