/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.assignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Selection;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.adapters.persistence.team.TeamProjector;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;

@Dependent
public class AssignmentProjector {

  private final TeamProjector teamProjector;

  public AssignmentProjector(@Nonnull TeamProjector teamProjector) {
    this.teamProjector = teamProjector;
  }

  /**
   * Selects basic fields of an assignment. Joins on team with a partial projection.
   *
   * @see TeamProjector#project(From, CriteriaBuilder)
   */
  public @Nonnull Selection<AssignmentEntityDtoPartial> project(
      @Nonnull From<?, Assignment> assignment, @Nonnull CriteriaBuilder cb) {
    return cb.construct(
        AssignmentEntityDtoPartial.class,
        assignment.get(AbstractBaseEntity_.id),
        assignment.get(Assignment_.assignmentId),
        assignment.join(Assignment_.task).get(AbstractBaseEntity_.id),
        assignment.join(Assignment_.task).get(Task_.title),
        teamProjector.project(assignment.join(Assignment_.team), cb),
        assignment.get(Assignment_.progress),
        assignment.get(Assignment_.score),
        assignment.get(Assignment_.published),
        assignment.get(Assignment_.lastActiveAt),
        assignment.get(Assignment_.createdAt));
  }
}
