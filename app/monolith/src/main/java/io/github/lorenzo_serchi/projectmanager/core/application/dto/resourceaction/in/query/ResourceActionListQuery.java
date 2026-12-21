/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction;

public class ResourceActionListQuery
    extends ListQuery<ResourceAction, ListOptionalField, ResourceActionCursor> {

  private <B extends ResourceActionListQuery.Builder<B>> ResourceActionListQuery(
      @Nonnull ResourceActionListQuery.Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull ResourceActionListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull ResourceActionCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<ResourceActionCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, ResourceAction, ListOptionalField, ResourceActionCursor> {

    private Builder(@Nonnull ResourceActionCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<ResourceActionCursor> cursor) {
      super(cursor);
    }

    public @Nonnull ResourceActionListQuery build() {
      return new ResourceActionListQuery(this);
    }
  }
}
