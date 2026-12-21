/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.math.BigDecimal;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class AssignmentCursor extends BaseCursor<Long> {

  private final FieldCursor<Byte> progressPercentage;
  private final FieldCursor<Instant> assignedAt;
  private final FieldCursor<Instant> lastActiveAt;
  private final FieldCursor<BigDecimal> scoreValue;

  public AssignmentCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.progressPercentage = null;
    this.assignedAt = null;
    this.lastActiveAt = null;
    this.scoreValue = null;
  }

  @JsonCreator
  AssignmentCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Byte> progressPercentage,
      @Nullable FieldCursor<Instant> assignedAt,
      @Nullable FieldCursor<Instant> lastActiveAt,
      @Nullable FieldCursor<BigDecimal> scoreValue,
      @Nonnull Instant expiry) {
    super(id, null, expiry);
    this.progressPercentage = progressPercentage;
    this.assignedAt = assignedAt;
    this.lastActiveAt = lastActiveAt;
    this.scoreValue = scoreValue;
  }

  public static @Nonnull AssignmentCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Byte> progressPercentage,
      @Nullable FieldCursor<Instant> assignedAt,
      @Nullable FieldCursor<Instant> lastActiveAt,
      @Nullable FieldCursor<BigDecimal> scoreValue,
      @Nonnull Instant now) {
    return new AssignmentCursor(
        id, progressPercentage, assignedAt, lastActiveAt, scoreValue, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Byte> getProgressPercentage() {
    return progressPercentage;
  }

  public @Nullable FieldCursor<Instant> getAssignedAt() {
    return assignedAt;
  }

  public @Nullable FieldCursor<Instant> getLastActiveAt() {
    return lastActiveAt;
  }

  public @Nullable FieldCursor<BigDecimal> getScoreValue() {
    return scoreValue;
  }
}
