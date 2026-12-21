/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.request.projectors;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.JpaUserProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.RequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request.TaskAssignmentRequestEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team_;

// Quarkus specific annotation. This can simply be removed in a standard Jakarta EE environment.
// This is needed as the bean is instantiated manually.
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
non-sealed class TaskAssignmentRequestProjector extends AbstractRequestProjector {

  private static final String TEAM_ID_ALIAS = "taskAssignmentRequest_teamId";
  private static final String TASK_ID_ALIAS = "taskAssignmentRequest_taskId";
  private static final String TASK_TITLE_ALIAS = "taskAssignmentRequest_taskTitle";
  private static final String ASSIGNMENT_ID_ALIAS = "taskAssignmentRequest_assignmentId";

  private final EntityManager em;
  private final JpaUserProjectionBundle jpaUserProjectionBundle;

  @Inject
  TaskAssignmentRequestProjector(
      @Nonnull EntityManager em, @Nonnull JpaUserProjectionBundle jpaUserProjectionBundle) {
    this.em = em;
    this.jpaUserProjectionBundle = jpaUserProjectionBundle;
  }

  @Override
  @Nonnull
  List<Selection<?>> projectAdditionalFields(
      @Nonnull Root<Request> request, @Nullable RequestListQuery query, @Nonnull JpaContext ctx) {
    final Root<TaskAssignmentRequest> taskAssignmentRequest =
        em.getCriteriaBuilder().treat(request, TaskAssignmentRequest.class);
    final Join<TaskAssignmentRequest, Task> task =
        ctx.join(taskAssignmentRequest, TaskAssignmentRequest_.task);
    final Join<TaskAssignmentRequest, Team> team =
        ctx.join(taskAssignmentRequest, TaskAssignmentRequest_.team);
    final Join<TaskAssignmentRequest, Assignment> assignment =
        ctx.join(taskAssignmentRequest, TaskAssignmentRequest_.assignment);
    return List.of(
        team.get(Team_.teamId).alias(TEAM_ID_ALIAS),
        task.get(Task_.taskId).alias(TASK_ID_ALIAS),
        task.get(Task_.title).alias(TASK_TITLE_ALIAS),
        assignment.get(Assignment_.assignmentId).alias(ASSIGNMENT_ID_ALIAS));
  }

  @Override
  @Nonnull
  RequestEntityDto toEntityDto(@Nonnull JpaAbstractBaseProjection proj, @Nonnull Tuple t) {
    final var requestEntityDto =
        TaskAssignmentRequestEntityDto.newBuilder()
            .teamId(proj.get(TEAM_ID_ALIAS, TeamIdExt.class, t))
            .taskId(proj.get(TASK_ID_ALIAS, TaskIdExt.class, t))
            .taskTitle(proj.get(TASK_TITLE_ALIAS, TaskTitle.class, t))
            .assignmentId(proj.get(ASSIGNMENT_ID_ALIAS, AssignmentIdExt.class, t));
    return super.toEntityDto(requestEntityDto, t, proj, jpaUserProjectionBundle).build();
  }
}
