/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;

public final class AssignmentPublishedStatusChanged extends AssignmentEvent {

  private final boolean published;

  AssignmentPublishedStatusChanged(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentIdExt aggregateId,
      boolean published) {
    super(id, timestamp, aggregateId);
    this.published = published;
  }

  public boolean published() {
    return published;
  }
}
