/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;

public class AnnouncementListQuery
    extends ListQuery<Announcement, ListOptionalField, AnnouncementCursor> {

  private <B extends Builder<B>> AnnouncementListQuery(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> Builder<B> newBuilder(@Nonnull AnnouncementListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull AnnouncementCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<AnnouncementCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull AnnouncementListQuery emptyQuery(@Nonnull Instant now) {
    return newBuilder(new AnnouncementCursor(now)).build();
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Announcement, ListOptionalField, AnnouncementCursor> {
    private Builder(@Nonnull AnnouncementCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<AnnouncementCursor> cursor) {
      super(cursor);
    }

    public @Nonnull AnnouncementListQuery build() {
      return new AnnouncementListQuery(this);
    }
  }
}
