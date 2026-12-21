/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Subquery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label.JpaLabelSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.team.JpaTeamSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentAdvisory_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByAdvisor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByAssignedCandidate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByAssignedTaskLabel;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByCreatedAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByCreatedBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByHonors;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByLastActiveAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByLastActiveBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByScoreGreaterThanOrEqualTo;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByScoreLessThan;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByStatusIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByTeam;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByTeamDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember_;

@ApplicationScoped
public class JpaAssignmentSpecificationMapper extends JpaBaseSpecificationMapper<Assignment, Long> {

  private final JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper;
  private final JpaTeamSpecificationMapper jpaTeamSpecificationMapper;
  private final JpaLabelSpecificationMapper jpaLabelSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;

  @Inject
  public JpaAssignmentSpecificationMapper(
      @Nonnull JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper,
      @Nonnull JpaTeamSpecificationMapper jpaTeamSpecificationMapper,
      @Nonnull JpaLabelSpecificationMapper jpaLabelSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(Assignment.class);
    this.jpaSpaceMemberSpecificationMapper = jpaSpaceMemberSpecificationMapper;
    this.jpaTeamSpecificationMapper = jpaTeamSpecificationMapper;
    this.jpaLabelSpecificationMapper = jpaLabelSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
  }

  public @Nonnull Subquery<Long> getAssignmentDbIdsMatching(
      @Nonnull Specification<Assignment> assignmentSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        assignmentSpecification,
        assignment -> assignment.get(AbstractBaseEntity_.id),
        Long.class,
        ctx,
        cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<Assignment> toJpaSpecification(
      @Nonnull LeafSpecification<Assignment> spec) {
    if (spec instanceof AssignmentSpecification assignmentSpecification) {
      return switch (assignmentSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByStatusIn byStatusIn -> toJpa(byStatusIn);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByLastActiveAfterOrAt byLastActiveAfterOrAt -> toJpa(byLastActiveAfterOrAt);
        case ByLastActiveBefore byLastActiveBefore -> toJpa(byLastActiveBefore);
        case ByScoreGreaterThanOrEqualTo byScoreGreaterThanOrEqualTo ->
            toJpa(byScoreGreaterThanOrEqualTo);
        case ByScoreLessThan byScoreLessThan -> toJpa(byScoreLessThan);
        case ByHonors byHonors -> toJpa(byHonors);
        case ByAdvisor byAdvisor -> toJpa(byAdvisor);
        case ByAssignedCandidate byAssignedCandidate -> toJpa(byAssignedCandidate);
        case ByTeam byTeam -> toJpa(byTeam);
        case ByTeamDbIdIn byTeamDbIdIn -> toJpa(byTeamDbIdIn);
        case ByAssignedTaskLabel byAssignedTaskLabel -> toJpa(byAssignedTaskLabel);
        case BySpace bySpace -> toJpa(bySpace);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByIdIn s) {
    return (assignment, cb, ctx) -> assignment.get(Assignment_.assignmentId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByDbIdIn s) {
    return (assignment, cb, ctx) -> assignment.get(AbstractBaseEntity_.id).in(s.assignmentDbIds());
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByTombstoned s) {
    return (assignment, cb, ctx) ->
        s.value()
            ? assignment.get(Assignment_.tombstonedAt).isNotNull()
            : assignment.get(Assignment_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByStatusIn s) {
    return (assignment, cb, ctx) -> assignment.get(Assignment_.status).in(s.states());
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (assignment, cb, ctx) ->
        cb.greaterThanOrEqualTo(assignment.get(Assignment_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByCreatedBefore s) {
    return (assignment, cb, ctx) -> cb.lessThan(assignment.get(Assignment_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByLastActiveAfterOrAt s) {
    return (assignment, cb, ctx) ->
        cb.greaterThanOrEqualTo(assignment.get(Assignment_.lastActiveAt), s.instant());
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByLastActiveBefore s) {
    return (assignment, cb, ctx) ->
        cb.lessThan(assignment.get(Assignment_.lastActiveAt), s.instant());
  }

  // TODO [test] what if no score
  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByScoreGreaterThanOrEqualTo s) {
    return (assignment, cb, ctx) ->
        cb.greaterThanOrEqualTo(
            assignment.get(Assignment_.score).get(AssignmentScore_.value), s.value());
  }

  // TODO [test] what if no score
  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByScoreLessThan s) {
    return (assignment, cb, ctx) ->
        cb.lessThan(assignment.get(Assignment_.score).get(AssignmentScore_.value), s.value());
  }

  // TODO [test] what if no score
  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByHonors s) {
    return (assignment, cb, ctx) ->
        cb.equal(assignment.get(Assignment_.score).get(AssignmentScore_.honors), s.value());
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByAdvisor s) {
    return (assignment, cb, ctx) ->
        ctx.join(assignment, Assignment_.advisories, JoinType.LEFT)
            .get(AssignmentAdvisory_.advisor)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaSpaceMemberSpecificationMapper.getSpaceMemberDbIdsMatching(
                    s.advisorSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByAssignedCandidate s) {
    return (assignment, cb, ctx) -> {
      final Join<Assignment, Team> assignedTeam = ctx.join(assignment, Assignment_.team);
      return ctx.join(assignedTeam, Team_.members)
          .get(TeamMember_.spaceMember)
          .get(AbstractBaseEntity_.id)
          .in(
              jpaSpaceMemberSpecificationMapper.getSpaceMemberDbIdsMatching(
                  s.candidateSpecification(), ctx, cb));
    };
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByTeam s) {
    return (assignment, cb, ctx) ->
        ctx.join(assignment, Assignment_.team)
            .get(AbstractBaseEntity_.id)
            .in(jpaTeamSpecificationMapper.getTeamDbIdsMatching(s.teamSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByTeamDbIdIn s) {
    return (assignment, cb, ctx) ->
        assignment.get(Assignment_.team).get(AbstractBaseEntity_.id).in(s.teamDbIds());
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull ByAssignedTaskLabel s) {
    return (assignment, cb, ctx) -> {
      final Join<Assignment, Task> assignmentTask = ctx.join(assignment, Assignment_.task);
      return ctx.join(assignmentTask, Task_.labelAssignments, JoinType.LEFT)
          .get(TaskLabelAssignment_.label)
          .get(AbstractBaseEntity_.id)
          .in(
              jpaLabelSpecificationMapper.getLabelAndDescendantDbIdsMatching(
                  s.labelSpecification(), ctx, cb));
    };
  }

  private @Nonnull JpaSpecification<Assignment> toJpa(@Nonnull BySpace s) {
    return (assignment, cb, ctx) ->
        assignment
            .get(Assignment_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }
}
