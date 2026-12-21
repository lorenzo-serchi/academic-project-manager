/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.SpaceQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class SpaceListQuery extends ListQuery<Space, SpaceListOptionalField, SpaceCursor> {

  private final HeadlineOptions descriptionHeadlineOptions;
  private final Integer descriptionSummaryCutoff;
  private final UserIdExt memberUserId;

  private <B extends Builder<B>> SpaceListQuery(@Nonnull Builder<B> builder) {
    super(builder);
    this.descriptionHeadlineOptions = builder.descriptionHeadlineOptions;
    this.descriptionSummaryCutoff = builder.descriptionSummaryCutoff;
    this.memberUserId = builder.memberUserId;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull SpaceListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    builder.descriptionHeadlineOptions = that.descriptionHeadlineOptions;
    builder.descriptionSummaryCutoff = that.descriptionSummaryCutoff;
    builder.memberUserId = that.memberUserId;
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull SpaceCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull Instant now) {
    return new Builder<>(new SpaceCursor(now));
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<SpaceCursor> pagination) {
    return new Builder<>(pagination);
  }

  public @Nonnull HeadlineOptions descriptionHeadlineOptions() {
    return descriptionHeadlineOptions;
  }

  public @Nullable Integer descriptionSummaryCutoff() {
    return descriptionSummaryCutoff;
  }

  public @Nullable UserIdExt memberUserId() {
    return memberUserId;
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Space, SpaceListOptionalField, SpaceCursor> {
    private HeadlineOptions descriptionHeadlineOptions =
        SpaceQueryRepository.DEFAULT_DESCRIPTION_HEADLINE_OPTIONS;
    private Integer descriptionSummaryCutoff =
        SpaceQueryRepository.DEFAULT_DESCRIPTION_SUMMARY_CUTOFF;
    private UserIdExt memberUserId;

    private Builder(@Nonnull SpaceCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<SpaceCursor> cursor) {
      super(cursor);
    }

    public @Nonnull B descriptionHeadlineOptions(@Nonnull HeadlineOptions options) {
      this.descriptionHeadlineOptions = options;
      return self();
    }

    public @Nonnull B descriptionSummaryCutoff(@Nullable Integer descriptionSummaryCutoff) {
      this.descriptionSummaryCutoff = descriptionSummaryCutoff;
      return self();
    }

    public @Nonnull B memberUserId(@Nullable UserIdExt memberUserId) {
      this.memberUserId = memberUserId;
      return self();
    }

    public @Nonnull SpaceListQuery build() {
      return new SpaceListQuery(this);
    }
  }
}
