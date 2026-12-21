/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.task;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Subquery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.assignment.JpaAssignmentSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label.JpaLabelSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.spacemember.JpaSpaceMemberSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByAssignedLabel;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByAssignmentDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByCreator;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByCreatorUserIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByRequested;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.BySpace;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.BySpaceDbIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByStatusIsIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByTextSearch;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByTitleContains;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.ByTombstoned;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task_;

@ApplicationScoped
public class JpaTaskSpecificationMapper extends JpaBaseSpecificationMapper<Task, Long> {

  private final JpaLabelSpecificationMapper jpaLabelSpecificationMapper;
  private final JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper;
  private final JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper;
  private final JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper;
  private final JpaUtils jpaUtils;

  @Inject
  public JpaTaskSpecificationMapper(
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaLabelSpecificationMapper jpaLabelSpecificationMapper,
      @Nonnull JpaSpaceMemberSpecificationMapper jpaSpaceMemberSpecificationMapper,
      @Nonnull JpaAssignmentSpecificationMapper jpaAssignmentSpecificationMapper,
      @Nonnull JpaSpaceSpecificationMapper jpaSpaceSpecificationMapper) {
    super(Task.class);
    this.jpaLabelSpecificationMapper = jpaLabelSpecificationMapper;
    this.jpaSpaceMemberSpecificationMapper = jpaSpaceMemberSpecificationMapper;
    this.jpaAssignmentSpecificationMapper = jpaAssignmentSpecificationMapper;
    this.jpaSpaceSpecificationMapper = jpaSpaceSpecificationMapper;
    this.jpaUtils = jpaUtils;
  }

  public @Nonnull Subquery<Long> getTaskDbIdsMatching(
      @Nonnull Specification<Task> taskSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        taskSpecification, task -> task.get(AbstractBaseEntity_.id), Long.class, ctx, cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<Task> toJpaSpecification(
      @Nonnull LeafSpecification<Task> spec) {
    if (spec instanceof TaskSpecification taskSpecification) {
      return switch (taskSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByTombstoned byTombstoned -> toJpa(byTombstoned);
        case ByTextSearch byTextSearch -> toJpa(byTextSearch);
        case ByTitle byTitle -> toJpa(byTitle);
        case ByTitleContains byTitleContains -> toJpa(byTitleContains);
        case ByStatusIsIn byStatusIsIn -> toJpa(byStatusIsIn);
        case ByRequested byRequested -> toJpa(byRequested);
        case ByCreator byCreator -> toJpa(byCreator);
        case ByCreatorUserIdIn byCreatorUserIdIn -> toJpa(byCreatorUserIdIn);
        case ByAssignedLabel byAssignedLabel -> toJpa(byAssignedLabel);
        case ByAssignment byAssignment -> toJpa(byAssignment);
        case ByAssignmentDbIdIn byAssignmentDbIdIn -> toJpa(byAssignmentDbIdIn);
        case BySpace bySpace -> toJpa(bySpace);
        case BySpaceDbIdIn bySpaceDbIdIn -> toJpa(bySpaceDbIdIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByIdIn s) {
    return (task, cb, ctx) -> task.get(Task_.taskId).in(s.ids());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByDbIdIn s) {
    return (task, cb, ctx) -> task.get(AbstractBaseEntity_.id).in(s.taskDbIds());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByTombstoned s) {
    return (task, cb, ctx) ->
        s.value()
            ? task.get(Task_.tombstonedAt).isNotNull()
            : task.get(Task_.tombstonedAt).isNull();
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByTextSearch s) {
    return (task, cb, ctx) ->
        jpaUtils.matchTextSearchQuery(task.get(Task_.searchVector), s.value());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByTitle s) {
    return (task, cb, ctx) -> cb.equal(task.get(Task_.title), s.value());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByTitleContains s) {
    return (task, cb, ctx) -> {
      final Expression<String> taskTitle =
          cb.lower(task.get(Task_.title).get(TaskTitle_.titleText));

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(taskTitle, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByStatusIsIn s) {
    return (task, cb, ctx) -> task.get(Task_.status).in(s.states());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByRequested s) {
    return (task, cb, ctx) ->
        s.value()
            ? cb.greaterThan(task.get(Task_.pendingRequestsCount), (short) 0)
            : cb.lessThanOrEqualTo(task.get(Task_.pendingRequestsCount), (short) 0);
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByCreator s) {
    return (task, cb, ctx) ->
        task.get(Task_.creator)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaSpaceMemberSpecificationMapper.getSpaceMemberDbIdsMatching(
                    s.creatorSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByCreatorUserIdIn s) {
    return (task, cb, ctx) -> task.get(Task_.creatorUserId).in(s.userIds());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByAssignedLabel s) {
    return (task, cb, ctx) ->
        ctx.join(task, Task_.labelAssignments, JoinType.LEFT)
            .get(TaskLabelAssignment_.label)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaLabelSpecificationMapper.getLabelAndDescendantDbIdsMatching(
                    s.labelSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByAssignment s) {
    return (task, cb, ctx) ->
        ctx.join(task, Task_.assignment, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(
                jpaAssignmentSpecificationMapper.getAssignmentDbIdsMatching(
                    s.assignmentSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull ByAssignmentDbIdIn s) {
    return (task, cb, ctx) ->
        ctx.join(task, Task_.assignment, JoinType.LEFT)
            .get(AbstractBaseEntity_.id)
            .in(s.assignmentDbIds());
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull BySpace s) {
    return (task, cb, ctx) ->
        task.get(Task_.space)
            .get(AbstractBaseEntity_.id)
            .in(jpaSpaceSpecificationMapper.getSpaceDbIdsMatching(s.spaceSpecification(), ctx, cb));
  }

  private @Nonnull JpaSpecification<Task> toJpa(@Nonnull BySpaceDbIdIn s) {
    return (task, cb, ctx) -> task.get(Task_.space).get(AbstractBaseEntity_.id).in(s.spaceDbIds());
  }
}
