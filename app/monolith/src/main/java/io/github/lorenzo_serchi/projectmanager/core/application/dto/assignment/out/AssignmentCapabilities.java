/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record AssignmentCapabilities<C extends Capability<?>>(
    @Nonnull C canCreateProgressReview,
    @Nonnull C canCreateTopic,
    @Nonnull C canChangeProgress,
    @Nonnull C canChangeScore,
    @Nonnull C canPublish,
    @Nonnull C canUnpublish,
    @Nonnull C canAddAdvisors,
    @Nonnull C canRemoveAdvisors,
    @Nonnull C canTombstone) {

  public AssignmentCapabilities {
    Objects.requireNonNull(canCreateProgressReview);
    Objects.requireNonNull(canCreateTopic);
    Objects.requireNonNull(canChangeProgress);
    Objects.requireNonNull(canChangeScore);
    Objects.requireNonNull(canPublish);
    Objects.requireNonNull(canUnpublish);
    Objects.requireNonNull(canAddAdvisors);
    Objects.requireNonNull(canRemoveAdvisors);
    Objects.requireNonNull(canTombstone);
  }
}
