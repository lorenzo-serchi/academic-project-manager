/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;

public class TeamMemberListQuery
    extends ListQuery<TeamMember, TeamMemberListOptionalField, TeamMemberCursor> {

  private <B extends Builder<B>> TeamMemberListQuery(@Nonnull Builder<B> builder) {
    super(builder);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull TeamMemberListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull Instant now) {
    return new Builder<>(new TeamMemberCursor(now));
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull TeamMemberCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<TeamMemberCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull TeamMemberListQuery emptyQuery(@Nonnull Instant now) {
    return newBuilder(new TeamMemberCursor(now)).build();
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, TeamMember, TeamMemberListOptionalField, TeamMemberCursor> {
    private Builder(@Nonnull TeamMemberCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<TeamMemberCursor> cursor) {
      super(cursor);
    }

    public @Nonnull TeamMemberListQuery build() {
      return new TeamMemberListQuery(this);
    }
  }
}
