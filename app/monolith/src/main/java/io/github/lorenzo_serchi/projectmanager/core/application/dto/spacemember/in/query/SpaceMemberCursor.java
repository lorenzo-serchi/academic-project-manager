/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class SpaceMemberCursor extends BaseCursor<Long> {

  private final FieldCursor<String> lastName;
  private final FieldCursor<Instant> joinedAt;

  public SpaceMemberCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.lastName = null;
    this.joinedAt = null;
  }

  @JsonCreator
  SpaceMemberCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<String> lastName,
      @Nullable FieldCursor<Instant> joinedAt,
      @Nonnull Instant expiry) {
    super(id, null, expiry);
    this.lastName = lastName;
    this.joinedAt = joinedAt;
  }

  public static @Nonnull SpaceMemberCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<String> lastName,
      @Nullable FieldCursor<Instant> joinedAt,
      @Nonnull Instant now) {
    return new SpaceMemberCursor(id, lastName, joinedAt, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<String> getLastName() {
    return lastName;
  }

  public @Nullable FieldCursor<Instant> getJoinedAt() {
    return joinedAt;
  }
}
