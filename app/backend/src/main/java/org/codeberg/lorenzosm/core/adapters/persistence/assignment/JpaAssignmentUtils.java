/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.assignment;

import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.userIsAdvising;
import static org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.userIsAssignedCandidate;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class JpaAssignmentUtils {

  private final JpaAssignmentSpecificationMapper assignmentSpecificationMapper;

  public JpaAssignmentUtils(
      @Nonnull JpaAssignmentSpecificationMapper assignmentSpecificationMapper) {
    this.assignmentSpecificationMapper = assignmentSpecificationMapper;
  }

  public @Nonnull Subquery<Assignment> getAssignmentsWhereUserIsAdvisor(
      @Nonnull UserId userId, @Nonnull CriteriaQuery<?> cq, @Nonnull CriteriaBuilder cb) {
    final Subquery<Assignment> sq = cq.subquery(Assignment.class);
    final Root<Assignment> assignment = sq.from(Assignment.class);
    final Predicate userIsTeamMember =
        assignmentSpecificationMapper
            .toJpa(userIsAdvising(userId))
            .toCriteriaPredicate(assignment, cq, cb);

    return sq.select(assignment).where(userIsTeamMember);
  }

  public @Nonnull Subquery<Assignment> getAssignmentsWhereUserIsTeamMember(
      @Nonnull UserId userId, @Nonnull CriteriaQuery<?> cq, @Nonnull CriteriaBuilder cb) {
    final Subquery<Assignment> sq = cq.subquery(Assignment.class);
    final Root<Assignment> assignment = sq.from(Assignment.class);
    final Predicate userIsTeamMember =
        assignmentSpecificationMapper
            .toJpa(userIsAssignedCandidate(userId))
            .toCriteriaPredicate(assignment, cq, cb);

    return sq.select(assignment).where(userIsTeamMember);
  }
}
