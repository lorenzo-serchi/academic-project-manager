/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class ResourceCommentCursor extends BaseCursor<Long> {

  private final FieldCursor<Instant> createdAt;

  public ResourceCommentCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.createdAt = null;
  }

  @JsonCreator
  ResourceCommentCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant expiry) {
    super(id, null, expiry);
    this.createdAt = createdAt;
  }

  public static @Nonnull ResourceCommentCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant now) {
    return new ResourceCommentCursor(id, createdAt, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Instant> getCreatedAt() {
    return createdAt;
  }
}
