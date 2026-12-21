/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;

public abstract class BaseCursor<I> {

  protected static final long DEFAULT_ID = 1L;
  protected static final FieldCursor<Long> DEFAULT_ID_CURSOR =
      FieldCursor.of(DEFAULT_ID, SortDirection.ASC);
  protected static final Duration DEFAULT_VALIDITY = Duration.ofMinutes(30);

  private final FieldCursor<I> id;
  private final FieldCursor<Double> textSearchRelevance;
  private final Instant expiry;

  protected BaseCursor(
      @Nonnull FieldCursor<I> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nonnull Instant expiry) {
    this.id = Objects.requireNonNull(id);
    this.textSearchRelevance = textSearchRelevance;
    this.expiry = Objects.requireNonNull(expiry);
  }

  public @Nonnull FieldCursor<I> getId() {
    return id;
  }

  public @Nullable FieldCursor<Double> getTextSearchRelevance() {
    return textSearchRelevance;
  }

  public @Nonnull Instant getExpiry() {
    return expiry;
  }
}
