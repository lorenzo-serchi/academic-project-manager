/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class ResourceActionCursor extends BaseCursor<Long> {

  private final FieldCursor<Instant> timestamp;

  public ResourceActionCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.timestamp = null;
  }

  @JsonCreator
  ResourceActionCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> timestamp,
      @Nonnull Instant expiry) {
    super(id, null, expiry);
    this.timestamp = timestamp;
  }

  public static @Nonnull ResourceActionCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> timestamp,
      @Nonnull Instant now) {
    return new ResourceActionCursor(id, timestamp, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Instant> getTimestamp() {
    return timestamp;
  }
}
