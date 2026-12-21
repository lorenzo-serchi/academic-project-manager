/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;

public final class InboxEntryCursor extends BaseCursor<InboxEntryId> {

  private static final FieldCursor<InboxEntryId> DEFAULT_ID =
      new FieldCursor<>(
          new InboxEntryId(BaseCursor.DEFAULT_ID, BaseCursor.DEFAULT_ID), SortDirection.ASC);

  private final FieldCursor<Instant> createdAt;

  public InboxEntryCursor(@Nonnull Instant now) {
    super(DEFAULT_ID, null, now.plus(DEFAULT_VALIDITY));
    this.createdAt = null;
  }

  @JsonCreator
  InboxEntryCursor(
      @Nonnull FieldCursor<InboxEntryId> id,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant expiry) {
    super(id, null, expiry);
    this.createdAt = createdAt;
  }

  public static @Nonnull InboxEntryCursor of(
      @Nonnull FieldCursor<InboxEntryId> id,
      @Nullable FieldCursor<Instant> createdAt,
      @Nonnull Instant now) {
    return new InboxEntryCursor(id, createdAt, now.plus(DEFAULT_VALIDITY));
  }

  public @Nullable FieldCursor<Instant> getCreatedAt() {
    return createdAt;
  }
}
