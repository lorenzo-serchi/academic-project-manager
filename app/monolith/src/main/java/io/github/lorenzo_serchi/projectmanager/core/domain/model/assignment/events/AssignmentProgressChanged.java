/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;

public final class AssignmentProgressChanged extends AssignmentEvent {

  private final AssignmentProgress progress;

  AssignmentProgressChanged(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentIdExt aggregateId,
      @Nonnull AssignmentProgress progress) {
    super(id, timestamp, aggregateId);
    this.progress = progress;
  }

  public AssignmentProgress progress() {
    return progress;
  }
}
