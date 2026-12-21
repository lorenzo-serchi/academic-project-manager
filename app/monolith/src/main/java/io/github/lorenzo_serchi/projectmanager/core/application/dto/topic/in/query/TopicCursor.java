/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class TopicCursor extends BaseCursor<Long> {

  private final FieldCursor<Instant> createdAt;
  private final FieldCursor<Instant> lastActiveAt;

  public TopicCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.createdAt = null;
    this.lastActiveAt = null;
  }

  @JsonCreator
  TopicCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<Instant> createdAt,
      @Nullable FieldCursor<Instant> lastActiveAt,
      @Nonnull Instant expiry) {
    super(id, textSearchRelevance, expiry);
    this.createdAt = createdAt;
    this.lastActiveAt = lastActiveAt;
  }

  public static @Nonnull TopicCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<Instant> createdAt,
      @Nullable FieldCursor<Instant> lastActiveAt,
      @Nonnull Instant now) {
    return new TopicCursor(
        id, textSearchRelevance, createdAt, lastActiveAt, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Instant> getCreatedAt() {
    return createdAt;
  }

  public @Nullable FieldCursor<Instant> getLastActiveAt() {
    return lastActiveAt;
  }
}
