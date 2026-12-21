/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;

public class RequestListQuery extends ListQuery<Request, ListOptionalField, RequestCursor> {

  private <B extends Builder<B>> RequestListQuery(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends RequestListQuery.Builder<B>> Builder<B> newBuilder(
      @Nonnull RequestListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull RequestCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<RequestCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull RequestListQuery emptyQuery(@Nonnull Instant now) {
    return newBuilder(new RequestCursor(now)).build();
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Request, ListOptionalField, RequestCursor> {
    private Builder(@Nonnull RequestCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<RequestCursor> cursor) {
      super(cursor);
    }

    public @Nonnull RequestListQuery build() {
      return new RequestListQuery(this);
    }
  }
}
