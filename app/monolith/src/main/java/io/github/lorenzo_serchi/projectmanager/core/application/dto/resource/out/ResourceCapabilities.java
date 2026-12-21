/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record ResourceCapabilities<C extends Capability<?>>(
    @Nonnull C canComment,
    @Nonnull C canAddChildren,
    @Nonnull C canMove,
    @Nonnull C canArchive,
    @Nonnull C canMoveToTrash,
    @Nonnull C canRename,
    @Nonnull C canAddLabels,
    @Nonnull C canRemoveLabels) {

  public ResourceCapabilities {
    Objects.requireNonNull(canComment);
    Objects.requireNonNull(canAddChildren);
    Objects.requireNonNull(canMove);
    Objects.requireNonNull(canArchive);
    Objects.requireNonNull(canMoveToTrash);
    Objects.requireNonNull(canRename);
    Objects.requireNonNull(canAddLabels);
    Objects.requireNonNull(canRemoveLabels);
  }
}
