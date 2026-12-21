/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class TeamMemberCursor extends BaseCursor<Long> {

  private final FieldCursor<Instant> joinedAt;

  public TeamMemberCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.joinedAt = null;
  }

  @JsonCreator
  TeamMemberCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> joinedAt,
      @Nonnull Instant expiry) {
    super(id, null, expiry);
    this.joinedAt = joinedAt;
  }

  public static @Nonnull TeamMemberCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Instant> joinedAt,
      @Nonnull Instant now) {
    return new TeamMemberCursor(id, joinedAt, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Instant> getJoinedAt() {
    return joinedAt;
  }
}
