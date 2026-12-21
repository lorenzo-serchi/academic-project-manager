/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class ResourceCursor extends BaseCursor<Long> {

  private final FieldCursor<Byte> depth;
  private final FieldCursor<String> name;
  private final FieldCursor<Integer> size;
  private final FieldCursor<Instant> createdAt;

  public ResourceCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.depth = null;
    this.name = null;
    this.size = null;
    this.createdAt = null;
  }

  @JsonCreator
  ResourceCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<Byte> depth,
      @Nullable FieldCursor<String> name,
      @Nullable FieldCursor<Integer> size,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant expiry) {
    super(id, textSearchRelevance, expiry);
    this.depth = depth;
    this.name = name;
    this.size = size;
    this.createdAt = createdAt;
  }

  public static @Nonnull ResourceCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<Byte> depth,
      @Nullable FieldCursor<String> name,
      @Nullable FieldCursor<Integer> size,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant now) {
    return new ResourceCursor(
        id, textSearchRelevance, depth, name, size, createdAt, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Byte> getDepth() {
    return depth;
  }

  public @Nullable FieldCursor<String> getName() {
    return name;
  }

  public @Nullable FieldCursor<Integer> getSize() {
    return size;
  }

  public @Nullable FieldCursor<Instant> getCreatedAt() {
    return createdAt;
  }
}
