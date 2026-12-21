/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in;

import static java.util.Collections.emptyList;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.ListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;

public class TeamListQuery extends ListQuery<Team, TeamListOptionalField, TeamCursor> {

  private final int teamMembersLimit;
  private final List<TeamMemberSortRule> teamMembersSortRules;

  private <B extends Builder<B>> TeamListQuery(@Nonnull Builder<B> builder) {
    super(builder);
    this.teamMembersLimit = builder.teamMembersLimit;
    this.teamMembersSortRules = List.copyOf(builder.teamMembersSortRules);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull TeamListQuery that) {
    final Builder<B> builder = newBuilder(that.cursor());
    ListQuery.copyFields(builder, that);
    builder.teamMembersLimit = that.teamMembersLimit;
    builder.teamMembersSortRules = List.copyOf(that.teamMembersSortRules);
    return builder;
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(@Nonnull TeamCursor cursor) {
    return new Builder<>(cursor);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder(
      @Nonnull CursorPagination<TeamCursor> pagination) {
    return new Builder<>(pagination);
  }

  public static @Nonnull TeamListQuery emptyQuery(@Nonnull Instant now) {
    return newBuilder(new TeamCursor(now)).build();
  }

  public int teamMembersLimit() {
    return teamMembersLimit;
  }

  public @Nonnull List<TeamMemberSortRule> teamMembersSortRules() {
    return teamMembersSortRules;
  }

  public static class Builder<B extends Builder<B>>
      extends ListQuery.Builder<B, Team, TeamListOptionalField, TeamCursor> {

    private int teamMembersLimit = QueryRepository.DEFAULT_LIMIT;
    private List<TeamMemberSortRule> teamMembersSortRules = emptyList();

    private Builder(@Nonnull TeamCursor cursor) {
      super(cursor);
    }

    private Builder(@Nonnull CursorPagination<TeamCursor> cursor) {
      super(cursor);
    }

    public @Nonnull B teamMembersLimit(int teamMembersLimit) {
      this.teamMembersLimit = teamMembersLimit;
      return self();
    }

    public @Nonnull B teamMembersSortRules(@Nonnull List<TeamMemberSortRule> teamMembersSortRules) {
      this.teamMembersSortRules = teamMembersSortRules;
      return self();
    }

    public @Nonnull TeamListQuery build() {
      return new TeamListQuery(this);
    }
  }
}
