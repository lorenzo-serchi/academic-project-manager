/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.task.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.Capability;

public record TaskCapabilities<C extends Capability<?>>(
    @Nonnull C canChangeTitle,
    @Nonnull C canChangeStatement,
    @Nonnull C canDraft,
    @Nonnull C canUnDraft,
    @Nonnull C canRequest,
    @Nonnull C canAddLabels,
    @Nonnull C canRemoveLabels,
    @Nonnull C canTombstone,
    @Nonnull C canAssign,
    @Nonnull C canRemoveAssignment) {

  public TaskCapabilities {
    Objects.requireNonNull(canChangeTitle);
    Objects.requireNonNull(canChangeStatement);
    Objects.requireNonNull(canDraft);
    Objects.requireNonNull(canUnDraft);
    Objects.requireNonNull(canRequest);
    Objects.requireNonNull(canAddLabels);
    Objects.requireNonNull(canRemoveLabels);
    Objects.requireNonNull(canTombstone);
    Objects.requireNonNull(canAssign);
    Objects.requireNonNull(canRemoveAssignment);
  }
}
