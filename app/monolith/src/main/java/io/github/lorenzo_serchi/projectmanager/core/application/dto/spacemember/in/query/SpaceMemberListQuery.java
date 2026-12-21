/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

public class SpaceMemberListQuery
    extends ListQuery<SpaceMember, SpaceMemberListOptionalField, SpaceMemberCursor> {

  private <B extends Builder<B>> SpaceMemberListQuery(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends SpaceMemberListQuery.Builder<B>> Builder<B> newBuilder(
      @Nonnull SpaceMemberListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull Instant now) {
    return new Builder<>(new SpaceMemberCursor(now));
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull SpaceMemberCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<SpaceMemberCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull SpaceMemberListQuery emptyQuery(@Nonnull Instant now) {
    return newBuilder(new SpaceMemberCursor(now)).build();
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, SpaceMember, SpaceMemberListOptionalField, SpaceMemberCursor> {
    private Builder(@Nonnull SpaceMemberCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<SpaceMemberCursor> cursor) {
      super(cursor);
    }

    public @Nonnull SpaceMemberListQuery build() {
      return new SpaceMemberListQuery(this);
    }
  }
}
