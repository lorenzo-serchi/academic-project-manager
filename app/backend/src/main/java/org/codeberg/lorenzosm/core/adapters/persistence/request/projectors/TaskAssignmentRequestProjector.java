/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.request.projectors;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import java.util.List;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.TaskAssignmentRequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TaskAssignmentRequest_;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
non-sealed class TaskAssignmentRequestProjector extends AbstractRequestProjector {

  private static final String TEAM_ID_ALIAS = "task_assignment-team_id";
  private static final String TASK_ID_ALIAS = "task_assignment-task_id";
  private static final String ASSIGNMENT_ID_ALIAS = "task_assignment-assignment_id";

  @Nonnull List<Selection<?>> project(
      @Nonnull Root<Request> request, @Nonnull CriteriaBuilder cb) {
    final Root<TaskAssignmentRequest> taskAssignmentRequest =
        cb.treat(request, TaskAssignmentRequest.class);
    return List.of(
        taskAssignmentRequest.get(TaskAssignmentRequest_.teamId).alias(TEAM_ID_ALIAS),
        taskAssignmentRequest.get(TaskAssignmentRequest_.taskId).alias(TASK_ID_ALIAS),
        taskAssignmentRequest.get(TaskAssignmentRequest_.assignmentId).alias(ASSIGNMENT_ID_ALIAS));
  }

  @Nonnull RequestEntityDto fromTuple(@Nonnull Tuple tuple) {
    final var requestEntityDto =
        TaskAssignmentRequestEntityDto.newBuilder()
            .teamId(tuple.get(TEAM_ID_ALIAS, TeamId.class))
            .taskId(tuple.get(TASK_ID_ALIAS, TaskId.class))
            .assignmentId(tuple.get(ASSIGNMENT_ID_ALIAS, AssignmentId.class));
    return super.fromTuple(requestEntityDto, tuple).build();
  }
}
