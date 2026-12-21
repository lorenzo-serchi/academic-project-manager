/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class TeamCursor extends BaseCursor<Long> {

  private final FieldCursor<Instant> lastActiveAt;
  private final FieldCursor<Instant> createdAt;
  private final FieldCursor<Byte> membersCount;

  public TeamCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.lastActiveAt = null;
    this.createdAt = null;
    this.membersCount = null;
  }

  @JsonCreator
  TeamCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> lastActiveAt,
      @Nullable FieldCursor<Instant> createdAt,
      @Nullable FieldCursor<Byte> membersCount,
      @Nonnull Instant expiry) {
    super(id, null, expiry);
    this.lastActiveAt = lastActiveAt;
    this.createdAt = createdAt;
    this.membersCount = membersCount;
  }

  public static @Nonnull TeamCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> lastActiveAt,
      @Nullable FieldCursor<Instant> createdAt,
      @Nullable FieldCursor<Byte> membersCount,
      @Nonnull Instant now) {
    return new TeamCursor(id, lastActiveAt, createdAt, membersCount, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Instant> getLastActiveAt() {
    return lastActiveAt;
  }

  public @Nullable FieldCursor<Instant> getCreatedAt() {
    return createdAt;
  }

  public @Nullable FieldCursor<Byte> getMembersCount() {
    return membersCount;
  }
}
