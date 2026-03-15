/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByAdvisorIn;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByArchived;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByAssigned;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByAssignedCandidateIn;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByCreator;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByDrafted;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByLabelIn;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByPublished;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.BySpaceIdIn;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.BySpaceWhereUserIsMember;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.BySpaceWhereUserIsOrganizer;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByTaskIdIn;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByTaskMatchesTextSearch;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.ByTitleContains;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment_;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.Label_;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember_;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;
import org.codeberg.lorenzosm.core.domain.model.team.TeamMember_;
import org.codeberg.lorenzosm.core.domain.model.team.Team_;

@Dependent
public class JpaTaskSpecificationMapper extends JpaBaseSpecificationMapper<Task> {

  private final JpaSpaceUtils spaceUtils;
  private final JpaUtils jpaUtils;

  public JpaTaskSpecificationMapper(@Nonnull JpaSpaceUtils spaceUtils, @Nonnull JpaUtils jpaUtils) {
    this.spaceUtils = spaceUtils;
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull JpaSpecification<Task> toJpaSpecification(
      @Nonnull LeafSpecification<Task> spec) {
    if (spec instanceof TaskSpecification taskSpecification) {
      return switch (taskSpecification) {
        case BySpaceIdIn bySpaceIdIn -> toJpa(bySpaceIdIn);
        case ByTitleContains byTitleContains -> toJpa(byTitleContains);
        case ByDrafted byDrafted -> toJpa(byDrafted);
        case ByAssigned byAssigned -> toJpa(byAssigned);
        case ByArchived byArchived -> toJpa(byArchived);
        case ByPublished byPublished -> toJpa(byPublished);
        case ByLabelIn byLabelIn -> toJpa(byLabelIn);
        case ByAdvisorIn byAdvisorIn -> toJpa(byAdvisorIn);
        case ByAssignedCandidateIn byAssignedCandidateIn -> toJpa(byAssignedCandidateIn);
        case ByCreator byCreator -> toJpa(byCreator);
        case BySpaceWhereUserIsMember bySpaceWhereUserIsMember -> toJpa(bySpaceWhereUserIsMember);
        case BySpaceWhereUserIsOrganizer bySpaceWhereUserIsOrganizer ->
            toJpa(bySpaceWhereUserIsOrganizer);
        case ByTaskIdIn byTaskIdIn -> toJpa(byTaskIdIn);
        case ByTaskMatchesTextSearch byTaskMatchesTextSearch -> toJpa(byTaskMatchesTextSearch);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull BySpaceIdIn s) {
    return (task, cq, cb) -> task.join(Task_.space).get(Space_.spaceId).in(s.spaceIds());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByTitleContains s) {
    return (task, cq, cb) -> {
      final Expression<String> taskTitle =
          cb.lower(task.get(Task_.title).get(TaskTitle_.titleText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(taskTitle, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByDrafted s) {
    return (task, cq, cb) -> cb.equal(task.get(Task_.drafted), s.value());
  }

  @Nonnull
  private JpaSpecification<Task> toJpa(@Nonnull ByAssigned s) {
    return (task, cq, cb) ->
        s.value() ? task.get(Task_.assignment).isNotNull() : task.get(Task_.assignment).isNull();
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByArchived s) {
    return (task, cq, cb) ->
        s.value()
            ? task.join(Task_.assignment, JoinType.LEFT).get(Assignment_.endedAt).isNotNull()
            : task.join(Task_.assignment, JoinType.LEFT).get(Assignment_.endedAt).isNull();
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByPublished s) {
    return (task, cq, cb) -> {
      final Path<Boolean> published =
          task.join(Task_.assignment, JoinType.LEFT).get(Assignment_.published);
      return s.value() ? cb.isTrue(published) : cb.or(cb.isFalse(published), published.isNull());
    };
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByLabelIn s) {
    return (task, cq, cb) -> {
      final Subquery<Long> sq = cq.subquery(Long.class);
      final Root<Task> taskSub = sq.correlate(task);
      final Join<Task, Label> taskLabels = taskSub.join(Task_.labels, JoinType.LEFT);
      return cb.equal(
          sq.select(cb.countDistinct(taskLabels))
              .where(taskLabels.get(Label_.labelId).in(s.labelIds())),
          s.labelIds().size());
    };
  }

  @Nonnull
  JpaSpecification<Task> toJpa(@Nonnull ByAdvisorIn s) {
    return (task, cq, cb) ->
        task.join(Task_.assignment, JoinType.LEFT)
            .join(Assignment_.advisors, JoinType.LEFT)
            .get(SpaceMember_.userId)
            .in(s.userIds());
  }

  @Nonnull
  JpaSpecification<Task> toJpa(@Nonnull ByAssignedCandidateIn s) {
    return (task, cq, cb) ->
        task.join(Task_.assignment, JoinType.LEFT)
            .join(Assignment_.team, JoinType.LEFT)
            .join(Team_.members, JoinType.LEFT)
            .get(TeamMember_.userId)
            .in(s.userIds());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByCreator s) {
    return (task, cq, cb) -> cb.equal(task.get(Task_.creatorUserId), s.userId());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull BySpaceWhereUserIsMember s) {
    return (task, cq, cb) ->
        task.get(Task_.space).in(spaceUtils.getSpacesWhereUserIsMember(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull BySpaceWhereUserIsOrganizer s) {
    return (task, cq, cb) ->
        task.get(Task_.space).in(spaceUtils.getSpacesWhereUserIsOrganizer(s.userId(), cq, cb));
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByTaskIdIn s) {
    return (task, cq, cb) -> task.get(Task_.taskId).in(s.ids());
  }

  @Nonnull
  JpaSpecification<Task> toJpa(@Nonnull ByTaskMatchesTextSearch s) {
    return (task, cq, cb) ->
        jpaUtils.getTextSearchPredicate(task.get(Task_.searchVector), s.value(), cb);
  }
}
