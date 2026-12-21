/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;

public final class AssignmentScoreChanged extends AssignmentEvent {

  private final AssignmentScore score;

  AssignmentScoreChanged(
      @Nonnull String id,
      @Nonnull Instant timestamp,
      @Nonnull AssignmentIdExt aggregateId,
      @Nonnull AssignmentScore score) {
    super(id, timestamp, aggregateId);
    this.score = Objects.requireNonNull(score);
  }

  public @Nonnull AssignmentScore score() {
    return score;
  }
}
