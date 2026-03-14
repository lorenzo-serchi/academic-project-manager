/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task;

import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.either;
import static org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder.whenever;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskIdIs;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskIsAssigned;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.taskIsDrafted;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsAdvisor;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsAssignedCandidate;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsCreator;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsMemberOfSpaceOfTask;
import static org.codeberg.lorenzosm.core.application.dto.task.in.TaskSpecification.userIsOrganizerOfSpaceOfTask;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.task.in.AddLabelToTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.GetTaskQuery;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.application.services.task.TaskService;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class TaskAuthorizationService {

  private final TaskService taskService;
  private final LoggedUser subject;
  private final AuthzUtils authzUtils;

  @Inject
  TaskAuthorizationService(
      @Nonnull LoggedUser subject,
      @Nonnull TaskService taskService,
      @Nonnull AuthzUtils authzUtils) {
    this.taskService = taskService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserId authorizeCreate() {
    authzUtils.ensureAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subject.getIdNonNull();
  }

  void authorizeAssignTaskLabel(@Nonnull AddLabelToTaskCommand command) {
    authzUtils.ensureAuthenticated();
    final UserId subjectId = subject.getIdNonNull();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    final Specification<Task> spec =
        SpecificationBuilder.<Task>newBuilder()
            .and(taskIdIs(command.taskId()))
            // professor must be the organizer
            .and(userIsOrganizerOfSpaceOfTask(subjectId))
            // professor cannot add labels to drafted tasks they have not created
            .and(whenever(taskIsDrafted()).then(userIsCreator(subjectId)))
            .build();
    if (!taskService.existsToSatisfy(spec)) {
      throw new ForbiddenException();
    }
  }

  @Nonnull
  GetTaskQuery authorizeGet(@Nonnull GetTaskQuery query) {
    final Specification<Task> filters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder(taskIdIs(query.taskId())));
    if (!taskService.existsToSatisfy(filters)) {
      throw new TaskNotFoundException(query.taskId());
    }
    return query;
  }

  @Nonnull
  Query<Task, TaskCursor> authorizeList(@Nonnull Query<Task, TaskCursor> query) {
    final Specification<Task> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());
    return Query.newBuilder(query).filter(authorizationFilters).build();
  }

  // read policy
  private @Nonnull Specification<Task> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Task> filters) {
    authzUtils.ensureAuthenticated();
    if (subject.isStudent() || subject.isProfessor()) {
      final UserId subjectId = subject.getIdNonNull();
      // students and professors must be members of the task's space
      filters.and(userIsMemberOfSpaceOfTask(subjectId));
      // students may only view assigned/unpublished tasks when they are assigned to them
      if (!subject.isProfessor()) {
        filters
            .and(
                whenever(taskIsAssigned())
                    .then(either(userIsAssignedCandidate(subjectId), userIsAdvisor(subjectId))))
            // FIXME: members of the team should be able to view the drafted task that a team leader
            // proposed to the space organizer
            .and(whenever(taskIsDrafted()).then(userIsCreator(subjectId)));
      }
    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }
    return filters.build();
  }
}
