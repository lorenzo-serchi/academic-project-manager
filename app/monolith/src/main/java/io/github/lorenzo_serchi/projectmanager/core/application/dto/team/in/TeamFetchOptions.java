/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in;

import static java.util.Collections.emptyList;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberSortRule;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class TeamFetchOptions {
  private final Set<TeamFetchOptionalField> fieldsToInclude;
  private final int teamMembersLimit;
  private final List<TeamMemberSortRule> teamMembersSortRules;
  private final UserIdExt requesterUserId;

  private TeamFetchOptions(@Nonnull Builder builder) {
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    teamMembersLimit = builder.teamMembersLimit;
    teamMembersSortRules = List.copyOf(builder.teamMembersSortRules);
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull TeamFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public @Nonnull Set<TeamFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nonnull List<TeamMemberSortRule> teamMembersSortRules() {
    return teamMembersSortRules;
  }

  public int teamMembersLimit() {
    return teamMembersLimit;
  }

  public @Nullable UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public static final class Builder {
    private Set<TeamFetchOptionalField> fieldsToInclude = new HashSet<>();
    private int teamMembersLimit = QueryRepository.DEFAULT_LIMIT;
    private List<TeamMemberSortRule> teamMembersSortRules = emptyList();
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder fieldsToInclude(@Nonnull Set<TeamFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public Builder teamMembersLimit(int teamMembersLimit) {
      this.teamMembersLimit = teamMembersLimit;
      return this;
    }

    public Builder teamMembersSortRules(@Nonnull List<TeamMemberSortRule> teamMembersSortRules) {
      this.teamMembersSortRules = teamMembersSortRules;
      return this;
    }

    public Builder requesterUserId(@Nullable UserIdExt requesterUserId) {
      this.requesterUserId = requesterUserId;
      return this;
    }

    public @Nonnull TeamFetchOptions build() {
      return new TeamFetchOptions(this);
    }
  }
}
