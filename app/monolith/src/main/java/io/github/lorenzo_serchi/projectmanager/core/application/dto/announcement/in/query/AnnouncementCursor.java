/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class AnnouncementCursor extends BaseCursor<Long> {

  private final FieldCursor<Instant> createdAt;

  public AnnouncementCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.createdAt = null;
  }

  @JsonCreator
  AnnouncementCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant expiry) {
    super(id, null, expiry);
    this.createdAt = createdAt;
  }

  public static @Nonnull AnnouncementCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant now) {
    return new AnnouncementCursor(id, createdAt, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Instant> getCreatedAt() {
    return createdAt;
  }
}
