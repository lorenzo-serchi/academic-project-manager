/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record TopicCapabilities<C extends Capability<?>>(
    @Nonnull C canPost,
    @Nonnull C canChangeTitle,
    @Nonnull C canChangeBody,
    @Nonnull C canChangeUrgency,
    @Nonnull C canLock,
    @Nonnull C canUnlock,
    @Nonnull C canAddLabels,
    @Nonnull C canRemoveLabels) {

  public TopicCapabilities {
    Objects.requireNonNull(canPost);
    Objects.requireNonNull(canChangeTitle);
    Objects.requireNonNull(canChangeBody);
    Objects.requireNonNull(canChangeUrgency);
    Objects.requireNonNull(canLock);
    Objects.requireNonNull(canUnlock);
    Objects.requireNonNull(canAddLabels);
    Objects.requireNonNull(canRemoveLabels);
  }
}
