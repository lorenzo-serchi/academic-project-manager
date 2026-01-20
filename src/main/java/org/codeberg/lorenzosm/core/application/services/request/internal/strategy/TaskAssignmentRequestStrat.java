/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.strategy;

import io.quarkus.arc.Unremovable;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateTaskAssignmentRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewTaskAssignmentRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.mappers.request.TaskAssignmentRequestMapper;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.core.domain.model.assignment.events.AssignmentEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.request.RequestRepository;
import org.codeberg.lorenzosm.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventPublisher;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamRepository;
import org.codeberg.lorenzosm.core.domain.model.team.exceptions.TeamNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.services.RequestDomainService;

// FIXME [portability] Quarkus specific annotation. This can simply be removed in a standard
//  Jakarta EE environment. This is needed as the bean is instantiated manually.
@Unremovable
@Dependent
non-sealed class TaskAssignmentRequestStrat
    implements RequestHandlingStrategy<
        CreateTaskAssignmentRequestCmd, ReviewTaskAssignmentRequestCmd, TaskAssignmentRequest> {

  private final TaskRepository taskRepository;
  private final TeamRepository teamRepository;
  private final TaskAssignmentRequestMapper requestMapper;
  private final SpaceMemberRepository spaceMemberRepository;
  private final RequestRepository requestRepository;
  private final RequestEventPublisher requestEventPublisher;
  private final RequestDomainService requestDomainService;
  private final AssignmentRepository assignmentRepository;
  private final AssignmentEventPublisher assignmentEventPublisher;

  @Inject
  TaskAssignmentRequestStrat(
      @Nonnull TaskRepository taskRepository,
      @Nonnull TeamRepository teamRepository,
      @Nonnull TaskAssignmentRequestMapper requestMapper,
      @Nonnull SpaceMemberRepository spaceMemberRepository,
      @Nonnull RequestRepository requestRepository,
      @Nonnull RequestEventPublisher requestEventPublisher,
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull AssignmentEventPublisher assignmentEventPublisher) {
    this.taskRepository = taskRepository;
    this.teamRepository = teamRepository;
    this.requestMapper = requestMapper;
    this.spaceMemberRepository = spaceMemberRepository;
    this.requestRepository = requestRepository;
    this.requestEventPublisher = requestEventPublisher;
    this.requestDomainService = requestDomainService;
    this.assignmentRepository = assignmentRepository;
    this.assignmentEventPublisher = assignmentEventPublisher;
  }

  @Override
  public @Nonnull RequestDto createRequest(@Nonnull CreateTaskAssignmentRequestCmd createCmd) {
    final Task task =
        taskRepository
            .findById(createCmd.taskId(), Task.LoadStrategy.LOAD_WITH_SPACE)
            .orElseThrow(() -> new TaskNotFoundException(createCmd.taskId()));
    final Team team =
        teamRepository
            .findById(createCmd.teamId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new TeamNotFoundException(createCmd.teamId()));
    final Space space = task.getSpace();
    final SpaceMember requester =
        spaceMemberRepository
            .findByUserIdInSpace(
                createCmd.requesterUserId(),
                space.getSpaceId(),
                SpaceMember.LoadStrategy.LOAD_WITH_USER)
            .orElseThrow(SpaceMemberNotFoundException::new);

    final TaskAssignmentRequest request =
        requestDomainService.createTaskAssignmentRequest(
            space, createCmd.message(), requester, task, team);

    requestRepository.add(request);

    requestEventPublisher.publish(request.extractDomainEvents());

    return requestMapper.toAppDto(request, space.getSpaceId(), requester.getUser(), null);
  }

  @Nonnull
  @Override
  public RequestDto getRequest(
      @Nonnull TaskAssignmentRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nullable User reviewerUser) {
    return requestMapper.toAppDto(request, spaceId, requesterUser, reviewerUser);
  }

  @Override
  public @Nonnull RequestDto reviewRequest(
      @Nonnull TaskAssignmentRequest request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nonnull SpaceMember reviewer,
      @Nonnull User reviewerUser,
      @Nonnull ReviewTaskAssignmentRequestCmd reviewCmd) {
    final Set<SpaceMember> advisors =
        spaceMemberRepository.findByUserIdsInSpaceOfTask(
            reviewCmd.getAdvisorUserIds(), request.getTaskId(), NoLoadStrategy.instance());

    requestDomainService
        .reviewTaskAssignmentRequest(
            request, reviewer, reviewCmd.accepted(), reviewCmd.reasonOfDenial(), advisors)
        .ifPresent(
            assignment -> {
              assignmentRepository.add(assignment);
              assignmentEventPublisher.publish(assignment.extractDomainEvents());
            });

    requestEventPublisher.publish(request.extractDomainEvents());

    return requestMapper.toAppDto(request, spaceId, requesterUser, reviewerUser);
  }
}
