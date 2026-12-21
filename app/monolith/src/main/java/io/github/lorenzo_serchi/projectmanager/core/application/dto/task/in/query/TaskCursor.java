/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class TaskCursor extends BaseCursor<Long> {

  private final FieldCursor<Instant> modifiedAt;
  private final FieldCursor<String> title;
  private final FieldCursor<Short> pendingRequestsCount;

  public TaskCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.modifiedAt = null;
    this.title = null;
    this.pendingRequestsCount = null;
  }

  @JsonCreator
  TaskCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<Instant> modifiedAt,
      @Nullable FieldCursor<String> title,
      @Nullable FieldCursor<Short> pendingRequestsCount,
      @Nonnull Instant expiry) {
    super(id, textSearchRelevance, expiry);
    this.modifiedAt = modifiedAt;
    this.title = title;
    this.pendingRequestsCount = pendingRequestsCount;
  }

  public static @Nonnull TaskCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<Instant> modifiedAt,
      @Nullable FieldCursor<String> title,
      @Nullable FieldCursor<Short> pendingRequestsCount,
      @Nonnull Instant now) {
    return new TaskCursor(
        id,
        textSearchRelevance,
        modifiedAt,
        title,
        pendingRequestsCount,
        now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Instant> getModifiedAt() {
    return modifiedAt;
  }

  public @Nullable FieldCursor<String> getTitle() {
    return title;
  }

  public @Nullable FieldCursor<Short> getPendingRequestsCount() {
    return pendingRequestsCount;
  }
}
