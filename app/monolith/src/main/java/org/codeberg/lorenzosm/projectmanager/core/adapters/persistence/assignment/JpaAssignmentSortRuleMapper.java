/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.assignment;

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
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentCursor;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.assignment.in.query.AssignmentSortRule;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentProgress_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentScore_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment_;

@Dependent
public class JpaAssignmentSortRuleMapper
    extends JpaAbstractSortRuleMapper<Assignment, AssignmentCursor> {

  @Inject
  public JpaAssignmentSortRuleMapper(@Nonnull EntityManager em) {
    super(em);
  }

  @Override
  protected @Nonnull JpaSortRule<?> toJpaSortRule(
      @Nonnull SortRule sortRule,
      @Nonnull From<?, Assignment> assignment,
      @Nonnull AssignmentCursor cursor,
      @Nonnull CriteriaBuilder cb,
      @Nonnull JpaContext ctx) {
    if (sortRule instanceof AssignmentSortRule assignmentSortRule) {
      return switch (assignmentSortRule.sortField()) {
        case PROGRESS ->
            JpaSortRule.of(
                assignment.get(Assignment_.progress).get(AssignmentProgress_.percentage),
                cursor.getProgressPercentage(),
                assignmentSortRule,
                cb);
        case ASSIGNED_AT ->
            JpaSortRule.of(
                assignment.get(Assignment_.createdAt),
                cursor.getAssignedAt(),
                assignmentSortRule,
                cb);
        case LAST_ACTIVE_AT ->
            JpaSortRule.of(
                assignment.get(Assignment_.lastActiveAt),
                cursor.getLastActiveAt(),
                assignmentSortRule,
                cb);
        case SCORE ->
            JpaSortRule.of(
                assignment.get(Assignment_.score).get(AssignmentScore_.value),
                cursor.getScoreValue(),
                assignmentSortRule,
                cb);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + sortRule);
    }
  }

  @Override
  protected @Nonnull JpaSortRule<?> getIdSortRule(
      @Nonnull From<?, Assignment> assignment,
      @Nonnull AssignmentCursor cursor,
      @Nonnull CriteriaBuilder cb) {
    return JpaSortRule.ofId(assignment.get(AbstractBaseEntity_.id), cursor.getId(), cb);
  }
}
