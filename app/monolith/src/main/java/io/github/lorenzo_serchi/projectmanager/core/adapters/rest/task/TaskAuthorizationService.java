/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.either;
import static io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.whenever;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskIsAssigned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskIsDrafted;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.taskIsNotPublished;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.userIsAdvisorOfTheTask;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.userIsAssignedCandidateOfTheTask;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.userIsCreatorOfTheTask;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.userIsMemberOfTheSpaceOfTheTask;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification.userIsOrganizerOfTheSpaceOfTheTask;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.List;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.RequestAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TaskService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class TaskAuthorizationService {

  private final RequestAuthorizationService requestAuthorizationService;
  private final TaskService taskService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  TaskAuthorizationService(
      @Nonnull RequestAuthorizationService requestAuthorizationService,
      @Nonnull UserIdentity subject,
      @Nonnull TaskService taskService,
      @Nonnull AuthzUtils authzUtils) {
    this.requestAuthorizationService = requestAuthorizationService;
    this.taskService = taskService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeTaskCreation() {
    return doAuthorizeTaskCreation();
  }

  @Nonnull
  UserIdExt authorizeTaskUpdate(@Nonnull TaskDto task) {
    return doAuthorizeTaskWrite(
        TaskIdExt.of(task.id()), task.creator() != null ? task.creator().get() : null);
  }

  void authorizeTaskTombstoning(@Nonnull TaskIdExt taskId) {
    doAuthorizeTaskWrite(taskId, null);
  }

  void authorizeTaskLabelAssignment(@Nonnull TaskLabelAssignmentCommand command) {
    doAuthorizeTaskLabelsChange(command.taskId());
  }

  void authorizeTaskLabelRemoval(@Nonnull TaskLabelAssignmentCommand command) {
    doAuthorizeTaskLabelsChange(command.taskId());
  }

  @Nonnull
  TaskFetchQuery authorizeTaskFetchFetchQuery(@Nonnull TaskFetchQuery query) {
    if (!taskService.existsToSatisfy(taskIdIs(query.taskId()).and(getAuthorizationFilters()))) {
      throw TaskException.ofNotFound(query.taskId());
    }
    return query;
  }

  @Nonnull
  TaskListQuery authorizeTaskListQuery(@Nonnull TaskListQuery query) {
    return TaskListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  public @Nonnull AuthzCapability isTaskCreationAuthorized() {
    return AuthzCapability.fromAuthzAssertion(this::doAuthorizeTaskCreation);
  }

  @Nonnull
  TaskCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull TaskDto task) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(
            () ->
                doAuthorizeTaskWrite(
                    TaskIdExt.of(task.id()), task.creator() != null ? task.creator().get() : null));

    final AuthzCapability labelsChangeCapability =
        AuthzCapability.fromAuthzAssertion(
            () -> doAuthorizeTaskLabelsChange(TaskIdExt.of(task.id())));
    return new TaskCapabilities<>(
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        requestAuthorizationService.isRequestCreationAuthorized(RequestType.TASK_ASSIGNMENT),
        labelsChangeCapability,
        labelsChangeCapability,
        writeCapability,
        AuthzCapability.ofGranted(),
        AuthzCapability.ofGranted());
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeTaskCreation() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor() && !subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  private @Nonnull UserIdExt doAuthorizeTaskWrite(
      @Nonnull TaskIdExt taskId, @Nullable SpaceMemberDto taskCreator) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (taskCreator != null) {
      if (!subject.hasId(Objects.requireNonNull(taskCreator.user()).get().id())) {
        throw new ForbiddenException();
      }
    } else {
      if (!taskService.existsToSatisfy(taskIdIs(taskId).and(userIsCreatorOfTheTask(subjectId)))) {
        throw new ForbiddenException();
      }
    }
    return subjectId;
  }

  /** <strong>Performance note</strong>: 1 query is performed */
  private void doAuthorizeTaskLabelsChange(@Nonnull TaskIdExt taskId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!taskService.existsToSatisfyAll(
        List.of(
            taskIdIs(taskId),
            userIsOrganizerOfTheSpaceOfTheTask(subjectId),
            whenever(taskIsDrafted()).then(userIsCreatorOfTheTask(subjectId))))) {
      throw new ForbiddenException();
    }
  }

  // read policy
  private @Nonnull Specification<Task> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsMemberOfTheSpaceOfTheTask(subjectId);
    } else if (subject.isStudent()) {
      // TODO [performance] check how all these filters perform
      return userIsMemberOfTheSpaceOfTheTask(subjectId)
          .and(
              whenever(
                  taskIsNotPublished()
                      .then(
                          whenever(taskIsAssigned())
                              .then(
                                  either(
                                      userIsAssignedCandidateOfTheTask(subjectId),
                                      userIsAdvisorOfTheTask(subjectId))))
                      .and(whenever(taskIsDrafted()).then(userIsCreatorOfTheTask(subjectId)))));
    } else {
      throw new ForbiddenException();
    }
  }
}
