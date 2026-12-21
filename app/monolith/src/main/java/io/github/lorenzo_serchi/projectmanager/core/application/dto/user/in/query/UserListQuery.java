/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

public class UserListQuery extends ListQuery<User, UserListOptionalField, UserCursor> {

  private <B extends Builder<B>> UserListQuery(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull UserListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull UserCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<UserCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull UserListQuery emptyQuery(@Nonnull Instant now) {
    return newBuilder(new UserCursor(now)).build();
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, User, UserListOptionalField, UserCursor> {
    private Builder(@Nonnull UserCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<UserCursor> cursor) {
      super(cursor);
    }

    public @Nonnull UserListQuery build() {
      return new UserListQuery(this);
    }
  }
}
