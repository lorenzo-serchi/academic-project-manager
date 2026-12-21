/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;

public class ResourceCommentListQuery
    extends ListQuery<ResourceComment, ListOptionalField, ResourceCommentCursor> {

  private <B extends Builder<B>> ResourceCommentListQuery(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull ResourceCommentListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull ResourceCommentCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<ResourceCommentCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, ResourceComment, ListOptionalField, ResourceCommentCursor> {

    private Builder(@Nonnull ResourceCommentCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<ResourceCommentCursor> cursor) {
      super(cursor);
    }

    public @Nonnull ResourceCommentListQuery build() {
      return new ResourceCommentListQuery(this);
    }
  }
}
