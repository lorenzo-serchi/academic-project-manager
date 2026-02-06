/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.assignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.JoinType;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByAdvisorIn;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByAssignedCandidateIn;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByAssignmentIdIn;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByHonors;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByLastActiveAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByLastActiveBefore;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByPublished;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByScoreGreaterThanOrEqualTo;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByScoreLessThan;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.BySpaceIdIn;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.BySpaceWhereUserIsMember;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.BySpaceWhereUserIsOrganizer;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentSpecification.ByTaskLabelIn;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentScore_;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.label.Label_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember_;
import org.codeberg.lorenzosm.core.domain.model.team.Team_;

@Dependent
public class JpaAssignmentSpecificationMapper extends JpaBaseSpecificationMapper<Assignment> {

  private final JpaSpaceUtils spaceUtils;

  @Inject
  JpaAssignmentSpecificationMapper(@Nonnull JpaSpaceUtils spaceUtils) {
    this.spaceUtils = spaceUtils;
  }

  @Override
  protected @Nonnull JpaSpecification<Assignment> toJpaSpecification(
      @Nonnull LeafSpecification<Assignment> spec) {
    if (spec instanceof AssignmentSpecification assignmentSpecification) {
      return switch (assignmentSpecification) {
        case ByAdvisorIn byAdvisorIn -> toJpa(byAdvisorIn);
        case ByAssignedCandidateIn byAssignedCandidateIn -> toJpa(byAssignedCandidateIn);
        case ByAssignmentIdIn byAssignmentIdIn -> toJpa(byAssignmentIdIn);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByLastActiveAfterOrAt byLastActiveAfterOrAt -> toJpa(byLastActiveAfterOrAt);
        case ByLastActiveBefore byLastActiveBefore -> toJpa(byLastActiveBefore);
        case ByHonors byHonors -> toJpa(byHonors);
        case ByPublished byPublished -> toJpa(byPublished);
        case ByScoreGreaterThanOrEqualTo byScoreGreaterThanOrEqualTo ->
            toJpa(byScoreGreaterThanOrEqualTo);
        case ByScoreLessThan byScoreLessThan -> toJpa(byScoreLessThan);
        case BySpaceIdIn bySpaceIdIn -> toJpa(bySpaceIdIn);
        case BySpaceWhereUserIsMember bySpaceWhereUserIsMember -> toJpa(bySpaceWhereUserIsMember);
        case BySpaceWhereUserIsOrganizer bySpaceWhereUserIsOrganizer ->
            toJpa(bySpaceWhereUserIsOrganizer);
        case ByTaskLabelIn byTaskLabelIn -> toJpa(byTaskLabelIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  JpaSpecification<Assignment> toJpa(@Nonnull ByAdvisorIn s) {
    return (assignment, cq, cb) ->
        assignment
            .join(Assignment_.advisors, JoinType.LEFT)
            .get(SpaceMember_.userId)
            .in(s.userIds());
  }

  JpaSpecification<Assignment> toJpa(@Nonnull ByAssignedCandidateIn s) {
    return (assignment, cq, cb) ->
        assignment
            .join(Assignment_.team)
            .join(Team_.members)
            .get(TeamMember_.userId)
            .in(s.userIds());
  }

  private JpaSpecification<Assignment> toJpa(@Nonnull ByAssignmentIdIn s) {
    return (assignment, cq, cb) -> assignment.get(Assignment_.assignmentId).in(s.ids());
  }

  private JpaSpecification<Assignment> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (assignment, cq, cb) ->
        cb.greaterThanOrEqualTo(assignment.get(Assignment_.createdAt), s.instant());
  }

  private JpaSpecification<Assignment> toJpa(@Nonnull ByCreatedBefore s) {
    return (assignment, cq, cb) -> cb.lessThan(assignment.get(Assignment_.createdAt), s.instant());
  }

  private JpaSpecification<Assignment> toJpa(@Nonnull ByLastActiveAfterOrAt s) {
    return (assignment, cq, cb) ->
        cb.greaterThanOrEqualTo(assignment.get(Assignment_.lastActiveAt), s.instant());
  }

  private JpaSpecification<Assignment> toJpa(@Nonnull ByLastActiveBefore s) {
    return (assignment, cq, cb) ->
        cb.lessThan(assignment.get(Assignment_.lastActiveAt), s.instant());
  }

  // TODO: [test] what if no score
  private JpaSpecification<Assignment> toJpa(@Nonnull ByHonors s) {
    return (assignment, cq, cb) ->
        cb.equal(assignment.get(Assignment_.score).get(AssignmentScore_.honors), s.value());
  }

  private JpaSpecification<Assignment> toJpa(@Nonnull ByPublished s) {
    return (assignment, cq, cb) -> cb.equal(assignment.get(Assignment_.published), s.value());
  }

  // FIXME [test] what if no score
  private JpaSpecification<Assignment> toJpa(@Nonnull ByScoreGreaterThanOrEqualTo s) {
    return (assignment, cq, cb) ->
        cb.greaterThanOrEqualTo(
            assignment.get(Assignment_.score).get(AssignmentScore_.value), s.value());
  }

  // FIXME [test] what if no score
  private JpaSpecification<Assignment> toJpa(@Nonnull ByScoreLessThan s) {
    return (assignment, cq, cb) ->
        cb.lessThan(assignment.get(Assignment_.score).get(AssignmentScore_.value), s.value());
  }

  private JpaSpecification<Assignment> toJpa(@Nonnull BySpaceIdIn s) {
    return (assignment, cq, cb) -> assignment.get(Assignment_.spaceId).in(s.spaceIds());
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull BySpaceWhereUserIsMember s) {
    return (assignment, cq, cb) ->
        assignment
            .join(Assignment_.task)
            .get(Task_.space)
            .in(spaceUtils.getSpacesWhereUserIsMember(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull BySpaceWhereUserIsOrganizer s) {
    return (assignment, cq, cb) ->
        assignment
            .get(Assignment_.task)
            .get(Task_.space)
            .in(spaceUtils.getSpacesWhereUserIsOrganizer(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByTaskLabelIn s) {
    return (assignment, cq, cb) ->
        assignment.join(Assignment_.task).join(Task_.labels).get(Label_.labelId).in(s.labelIds());
  }
}
