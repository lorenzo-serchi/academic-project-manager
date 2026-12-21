/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;

public class TopicMessageListQuery
    extends ListQuery<TopicMessage, ListOptionalField, TopicMessageCursor> {

  private <B extends Builder<B>> TopicMessageListQuery(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull TopicMessageListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull TopicMessageCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull Instant now) {
    return new Builder<>(new TopicMessageCursor(now));
  }

  public static <B extends Builder<B>> Builder<B> newBuilder(
      @Nonnull CursorPagination<TopicMessageCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, TopicMessage, ListOptionalField, TopicMessageCursor> {
    private Builder(@Nonnull TopicMessageCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<TopicMessageCursor> cursor) {
      super(cursor);
    }

    public @Nonnull TopicMessageListQuery build() {
      return new TopicMessageListQuery(this);
    }
  }
}
