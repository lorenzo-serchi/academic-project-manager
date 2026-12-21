/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;

public final class FaqCursor extends BaseCursor<Long> {

  private final FieldCursor<String> question;
  private final FieldCursor<Instant> createdAt;

  public FaqCursor(@Nonnull Instant now) {
    super(DEFAULT_ID_CURSOR, null, now.plus(DEFAULT_VALIDITY));
    this.question = null;
    this.createdAt = null;
  }

  @JsonCreator
  FaqCursor(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<String> question,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant expiry) {
    super(id, textSearchRelevance, expiry);
    this.question = question;
    this.createdAt = createdAt;
  }

  public static @Nonnull FaqCursor of(
      @Nonnull FieldCursor<Long> id,
      @Nullable FieldCursor<Double> textSearchRelevance,
      @Nullable FieldCursor<String> question,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant now) {
    return new FaqCursor(id, textSearchRelevance, question, createdAt, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<String> getQuestion() {
    return question;
  }

  public @Nullable FieldCursor<Instant> getCreatedAt() {
    return createdAt;
  }
}
