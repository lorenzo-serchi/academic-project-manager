/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore;

public final class AssignmentEnded extends AssignmentEvent {

  private final AssignmentScore score;

  AssignmentEnded(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentId aggregateId,
      @Nonnull AssignmentScore score) {
    super(id, timestamp, aggregateId);
    this.score = score;
  }

  public AssignmentScore score() {
    return score;
  }
}
