/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.assignment.in;

import jakarta.annotation.Nullable;
import java.math.BigDecimal;
import java.time.Instant;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;

public final class AssignmentCursor extends BaseCursor<Assignment> {

  private Byte progressPercentage;
  private Instant assignedAt;
  private BigDecimal scoreValue;

  public AssignmentCursor() {}

  public AssignmentCursor(
      long id,
      @Nullable Byte progressPercentage,
      @Nullable Instant assignedAt,
      @Nullable BigDecimal scoreValue) {
    super(id);
    this.progressPercentage = progressPercentage;
    this.assignedAt = assignedAt;
    this.scoreValue = scoreValue;
  }

  public @Nullable Byte getProgressPercentage() {
    return progressPercentage;
  }

  public @Nullable Instant getAssignedAt() {
    return assignedAt;
  }

  public @Nullable BigDecimal getScoreValue() {
    return scoreValue;
  }
}
