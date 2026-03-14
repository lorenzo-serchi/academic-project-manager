/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.team;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.order.JpaSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamCursor;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSortRule;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSortRule.TeamSortField;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.Team_;

@Dependent
public class JpaTeamSortRuleMapper extends JpaBaseSortRuleMapper<Team, TeamCursor> {

  @Override
  protected @Nonnull Expression<?> mapField(
      @Nonnull FieldSortRule<Team> fieldSortRule, @Nonnull Root<Team> team) {
    final SortField sortField = fieldSortRule.sortField();
    if (sortField instanceof TeamSortField teamSortField) {
      return switch (teamSortField) {
        case LAST_ACTIVE -> team.get(Team_.lastActiveAt);
        case CREATED_AT -> team.get(Team_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }

  @Override
  protected @Nullable JpaSortRule<?> toOrder(
      @Nonnull SortRule<Team> sortRule,
      @Nonnull Root<Team> team,
      @Nonnull TeamCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    if (sortRule
        instanceof TeamSortRule(TeamSortField sortField, SortRule.SortDirection sortDirection)) {
      return switch (sortField) {
        case LAST_ACTIVE ->
            JpaSortRule.of(team.get(Team_.lastActiveAt), cursor.getLastActiveAt(), sortDirection, cb);
        case CREATED_AT ->
            JpaSortRule.of(team.get(Team_.createdAt), cursor.getCreatedAt(), sortDirection, cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }
}
