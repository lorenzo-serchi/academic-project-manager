/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task;

import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.either;
import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.whenever;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskIdIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskIsAssigned;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskIsNotPublished;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsAdvisor;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsAssignedCandidate;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsMemberOfSpace;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.Optional;
import org.codeberg.lorenzosm.common.adapters.rest.auth.BaseAuthorizationService;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.task.in.GetTaskQuery;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskSummaryDto;
import org.codeberg.lorenzosm.core.application.services.task.TaskService;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class TaskAuthorizationService extends BaseAuthorizationService {

  private final TaskService taskService;

  @Inject
  TaskAuthorizationService(@Nonnull LoggedUser subject, @Nonnull TaskService taskService) {
    super(subject);
    this.taskService = taskService;
  }

  @Nonnull
  UserId authorizeCreate() {
    ensureAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
  }

  @Nonnull
  GetTaskQuery authorizeGet(@Nonnull GetTaskQuery query) {
    // define policy
    final Specification<Task> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(taskIdIs(query.taskId())));

    // fetch the task to enforce the policy
    final Optional<TaskSummaryDto> task =
        taskService.listTasks(Query.with(filters)).getData().stream().findFirst();

    // if query was successful then the client may fetch the full representation
    if (task.isPresent()) {
      final TaskSummaryDto foundTask = task.get();
      final String requestedTaskId = query.taskId().asString();
      if (requestedTaskId.equals(foundTask.getId())) {
        return query;
      } else {
        throw new TaskNotFoundException(query.taskId());
      }
    } else {
      throw new TaskNotFoundException(query.taskId());
    }
  }

  @Nonnull
  Query<Task> authorizeList(@Nonnull Query<Task> query) {
    final Specification<Task> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());

    return Query.<Task>newBuilder(query).filter(authorizationFilters).build();
  }

  // read policy
  private @Nonnull Specification<Task> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Task> filter) {
    ensureAuthenticated();
    if (subject.isStudent() || subject.isProfessor()) {
      final UserId subjectId = subject.getIdNonNull();

      // students and professors must be members of the task's space
      filter.and(userIsMemberOfSpace(subjectId));

      // students may only view assigned/unpublished tasks when they are assigned to them
      if (!subject.isProfessor()) {
        filter.and(
            whenever(taskIsAssigned().or(taskIsNotPublished()))
                .then(either(userIsAssignedCandidate(subjectId), userIsAdvisor(subjectId))));
      }
    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }

    return filter.build();
  }
}
