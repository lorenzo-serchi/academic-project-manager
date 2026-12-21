/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntryCursor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;

public class InboxEntryListQuery
    extends ListQuery<InboxEntry, ListOptionalField, InboxEntryCursor> {

  private <B extends Builder<B>> InboxEntryListQuery(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends InboxEntryListQuery.Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull InboxEntryListQuery that) {
    final InboxEntryListQuery.Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull InboxEntryCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<InboxEntryCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull InboxEntryListQuery emptyQuery(@Nonnull Instant now) {
    return newBuilder(new InboxEntryCursor(now)).build();
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, InboxEntry, ListOptionalField, InboxEntryCursor> {
    private Builder(@Nonnull InboxEntryCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<InboxEntryCursor> cursor) {
      super(cursor);
    }

    public @Nonnull InboxEntryListQuery build() {
      return new InboxEntryListQuery(this);
    }
  }
}
