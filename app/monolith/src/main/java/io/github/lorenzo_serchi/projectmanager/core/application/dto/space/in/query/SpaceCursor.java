/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class SpaceCursor extends BaseCursor<Long> {

  private final FieldCursor<String> name;
  private final FieldCursor<Instant> createdAt;
  private final FieldCursor<Short> membersCount;

  public SpaceCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.name = null;
    this.createdAt = null;
    this.membersCount = null;
  }

  @JsonCreator
  SpaceCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<String> name,
      @Nullable FieldCursor<Instant> createdAt,
      @Nullable FieldCursor<Short> membersCount,
      @Nonnull Instant expiry) {
    super(id, textSearchRelevance, expiry);
    this.name = name;
    this.createdAt = createdAt;
    this.membersCount = membersCount;
  }

  public static @Nonnull SpaceCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<String> name,
      @Nullable FieldCursor<Instant> createdAt,
      @Nullable FieldCursor<Short> membersCount,
      @Nonnull Instant now) {
    return new SpaceCursor(
        id, textSearchRelevance, name, createdAt, membersCount, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<String> getName() {
    return name;
  }

  public @Nullable FieldCursor<Instant> getCreatedAt() {
    return createdAt;
  }

  public @Nullable FieldCursor<Short> getMembersCount() {
    return membersCount;
  }
}
