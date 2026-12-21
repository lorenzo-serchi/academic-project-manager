/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class UserCursor extends BaseCursor<Long> {

  private final FieldCursor<String> lastName;
  private final FieldCursor<Instant> createdAt;

  public UserCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.lastName = null;
    this.createdAt = null;
  }

  @JsonCreator
  UserCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<String> lastName,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant expiry) {
    super(id, null, expiry);
    this.lastName = lastName;
    this.createdAt = createdAt;
  }

  public static @Nonnull UserCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<String> lastName,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant now) {
    return new UserCursor(id, lastName, createdAt, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<String> getLastName() {
    return lastName;
  }

  public @Nullable FieldCursor<Instant> getCreatedAt() {
    return createdAt;
  }
}
