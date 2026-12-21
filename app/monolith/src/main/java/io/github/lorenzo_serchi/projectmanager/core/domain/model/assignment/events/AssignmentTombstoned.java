/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentStatus;

public final class AssignmentTombstoned extends AssignmentEvent {

  private final AssignmentStatus status;

  AssignmentTombstoned(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentIdExt aggregateId,
      @Nonnull AssignmentStatus status) {
    super(id, timestamp, aggregateId);
    this.status = Objects.requireNonNull(status);
  }

  public @Nonnull AssignmentStatus status() {
    return status;
  }
}
