/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.team;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Selection;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.adapters.persistence.team.JpaTeamRepository.TeamEntityDtoPartial;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.Team_;

@Dependent
public class TeamProjector {

  /** Selects basic fields of a team. */
  @Nonnull
  public Selection<TeamEntityDtoPartial> project(
      @Nonnull From<?, Team> team, @Nonnull CriteriaBuilder cb) {
    return cb.construct(
        TeamEntityDtoPartial.class,
        team.get(AbstractBaseEntity_.id),
        team.get(Team_.teamId),
        team.get(Team_.leaderUserId),
        team.get(Team_.membersCount),
        team.get(Team_.verified),
        team.get(Team_.discoverable),
        team.get(Team_.createdAt),
        team.get(Team_.lastActiveAt));
  }
}
