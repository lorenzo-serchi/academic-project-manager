/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.team;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseSortRuleMapper;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortField;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamSortRule.TeamSortField;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.Team_;

@Dependent
public class JpaTeamSortRuleMapper extends JpaBaseSortRuleMapper<Team> {

  @Override
  protected @Nonnull Expression<?> getSortTarget(
      @Nonnull SingletonSortRule<Team> singletonSortRule,
      @Nonnull Root<Team> team){
    final SortField sortField = singletonSortRule.sortField();
    if (sortField instanceof TeamSortField teamSortField) {
      return switch (teamSortField) {
        case LAST_ACTIVE -> team.get(Team_.lastActiveAt);
        case CREATED_AT -> team.get(Team_.createdAt);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortField);
    }
  }
}
