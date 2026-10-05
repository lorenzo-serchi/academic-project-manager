/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.team;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaAbstractSortRuleMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.sorting.JpaSortRule;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaContext;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamSortRule;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team_;

@Dependent
public class JpaTeamSortRuleMapper extends JpaAbstractSortRuleMapper<Team, TeamCursor> {

  @Inject
  public JpaTeamSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Team> team,
      @Nonnull TeamCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof TeamSortRule teamSortRule) {
      return switch (teamSortRule.sortField()) {
        case LAST_ACTIVE ->
            JpaSortRule.of(
                team.get(Team_.lastActiveAt), cursor.getLastActiveAt(), teamSortRule, cb);
        case CREATED_AT ->
            JpaSortRule.of(team.get(Team_.createdAt), cursor.getCreatedAt(), teamSortRule, cb);
        case MEMBERS_COUNT ->
            JpaSortRule.of(
                team.get(Team_.membersCount), cursor.getMembersCount(), teamSortRule, cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Team> team, @Nonnull TeamCursor cursor, @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(team.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
