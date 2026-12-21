/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal.request.strategy;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceOfTheSpaceMemberIs;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.time.Clock;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.TaskAssignmentRequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.TaskAssignmentRequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.Request;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events.SpaceMemberEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task.TaskLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.events.TaskEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team.TeamLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.events.TeamEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.request.TaskAssignmentRequestDomainService;

// @Unremovable is a Quarkus-specific annotation. It can simply be removed in a standard Jakarta EE
// environment (it is needed as the bean is instantiated manually).
// (see: https://quarkus.io/guides/cdi-reference#eliminate_false_positives)
@Unremovable
@Dependent
non-sealed class TaskAssignmentRequestStrat
    implements RequestHandlingStrategy<
        TaskAssignmentRequestCreationCmd, TaskAssignmentRequestReviewCmd, TaskAssignmentRequest> {

  private final Clock clock;
  private final TaskRepository taskRepository;
  private final TeamRepository teamRepository;
  private final SpaceMemberRepository spaceMemberRepository;
  private final TaskAssignmentRequestDomainService requestDomainService;
  private final AssignmentEventPublisher assignmentEventPublisher;
  private final TeamEventPublisher teamEventPublisher;
  private final TaskEventPublisher taskEventPublisher;
  private final SpaceMemberEventPublisher spaceMemberEventPublisher;

  @Inject
  TaskAssignmentRequestStrat(
      @Nonnull Clock clock,
      @Nonnull TaskRepository taskRepository,
      @Nonnull TeamRepository teamRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull TaskAssignmentRequestDomainService requestDomainService,
      @Nonnull AssignmentEventPublisher assignmentEventPublisher,
      @Nonnull TeamEventPublisher teamEventPublisher,
      @Nonnull TaskEventPublisher taskEventPublisher,
      @Nonnull SpaceMemberEventPublisher spaceMemberEventPublisher) {
    this.clock = clock;
    this.taskRepository = taskRepository;
    this.teamRepository = teamRepository;
    this.spaceMemberRepository = spaceMemberRepository;
    this.requestDomainService = requestDomainService;
    this.assignmentEventPublisher = assignmentEventPublisher;
    this.teamEventPublisher = teamEventPublisher;
    this.taskEventPublisher = taskEventPublisher;
    this.spaceMemberEventPublisher = spaceMemberEventPublisher;
  }

  @Override
  public @Nonnull Request createRequest(@Nonnull TaskAssignmentRequestCreationCmd creationCmd) {
    // FIXME [security] [before-prod] this leaks existence of tasks (e.g., drafted tasks not created
    //   by the user).
    //   The creationCmd should likely include a specification (provided by an AuthZ service) to
    //   hide unauthorized tasks, used here by calling the Repository#loadBy() method. This way
    //   the user receives 404 instead of a revealing error such as 'only the creator of the draft
    //   can request its assignment to a team where they are the leader'.
    //   This is a big security concern that presents itself not only in this method, but across
    //   the entire application. It will need to be fixed before production.
    final Task task =
        taskRepository
            .loadById(creationCmd.taskId(), Loading.with(TaskLoadableField.SPACE).build())
            .orElseThrow(() -> TaskException.ofNotFound(creationCmd.taskId()));
    final Team team =
        teamRepository
            .loadById(creationCmd.teamId(), Loading.with(TeamLoadableField.SPACE).build())
            .orElseThrow(() -> TeamException.ofNotFound(creationCmd.teamId()));
    final SpaceMember requester =
        spaceMemberRepository
            .loadBy(
                spaceMemberUserIdIs(creationCmd.requesterUserId())
                    .and(spaceOfTheSpaceMemberIs(team.getSpace())),
                Loading.with(SpaceMemberLoadableField.SPACE).build())
            .orElseThrow(
                () -> SpaceMemberException.ofNotFoundForUser(creationCmd.requesterUserId()));
    return requestDomainService.createTaskAssignmentRequest(
        task, team, creationCmd.message(), requester, clock.instant());
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code request} is expected to be loaded with its {@code space}, its {@code requester},
   *       its {@code task} (and its {@code space}), and its {@code team} (and its {@code space}).
   *   <li>{@code reviewer} is expected to be loaded with its {@code space}.
   * </ul>
   */
  @Override
  public void reviewRequest(
      @Nonnull TaskAssignmentRequest request,
      @Nonnull SpaceMember reviewer,
      @Nonnull TaskAssignmentRequestReviewCmd reviewCmd) {
    final Set<SpaceMember> advisors =
        spaceMemberRepository.loadAll(
            spaceMemberUserIdIsIn(reviewCmd.getAdvisorUserIds())
                .and(spaceOfTheSpaceMemberIs(request.getSpace())),
            Loading.with(SpaceMemberLoadableField.SPACE).lockingWith(LockType.OPTIMISTIC).build());
    requestDomainService
        .reviewTaskAssignmentRequest(
            request,
            reviewer,
            reviewCmd.accepted(),
            reviewCmd.reasonOfDenial(),
            advisors,
            clock.instant())
        .ifPresent(
            assignment -> assignmentEventPublisher.publish(assignment.extractDomainEvents()));
    teamEventPublisher.publish(request.getTeam().extractDomainEvents());
    taskEventPublisher.publish(request.getTask().extractDomainEvents());
    advisors.forEach(advisor -> spaceMemberEventPublisher.publish(advisor.extractDomainEvents()));
  }
}
