/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services.request;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.spaceOfTheTeamIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.teamIsNotAssigned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.teamIsVerified;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamSpecification.teamLeaderIsTheSpaceMember;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.TriDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.TaskAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.AssignmentDomainService;

@ApplicationScoped
public class TaskAssignmentRequestDomainService {

  // Domain Assertion
  private static final BiDomainAssertion<TaskAssignmentRequest, SpaceMember> accepting =
      (request, reviewer, runner) ->
          RequestDomainService.reviewerIsOrganizer.assertFor(request, reviewer);

  private static final BiDomainAssertion<TaskAssignmentRequest, SpaceMember> denying =
      (request, reviewer, runner) ->
          RequestDomainService.reviewerIsOrganizer.assertFor(request, reviewer);

  private final RequestRepository requestRepository;
  private final RequestDomainService requestDomainService;
  private final AssignmentDomainService assignmentDomainService;
  private final TeamRepository teamRepository;

  @Inject
  public TaskAssignmentRequestDomainService(
      @Nonnull RequestRepository requestRepository,
      @Nonnull RequestDomainService requestDomainService,
      @Nonnull AssignmentDomainService assignmentDomainService,
      @Nonnull TeamRepository teamRepository) {
    this.requestRepository = requestRepository;
    this.requestDomainService = requestDomainService;
    this.assignmentDomainService = assignmentDomainService;
    this.teamRepository = teamRepository;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   *   <li>0-3 queries are performed
   * </ul>
   */
  public TaskAssignmentRequest createTaskAssignmentRequest(
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Instant now) {
    getCreatingAssertion().assertFor(task, team, requester);
    final TaskAssignmentRequest request =
        RequestFactory.initializeTaskAssignmentRequest(task, team, message, requester, now);
    requestRepository.add(request);
    return request;
  }

  /**
   * <strong>Performance note</strong>:
   *
   * <p>0-2 queries are performed
   *
   * <ul>
   *   <li>{@code request} is expected to be loaded with its {@code space}, its {@code requester},
   *       its {@code task} (and its {@code space}), and its {@code team} (and its {@code space}).
   *   <li>{@code reviewer} is expected to be loaded with its {@code space}.
   *   <li>{@code advisors} are expected to be loaded with their {@code space}.
   * </ul>
   */
  public Optional<Assignment> reviewTaskAssignmentRequest(
      @Nonnull TaskAssignmentRequest request,
      @Nonnull SpaceMember reviewer,
      boolean accepted,
      @Nullable RequestMessage reasonOfDenial,
      @Nonnull Set<SpaceMember> advisors,
      @Nonnull Instant now) {
    final Assignment assignment;
    if (accepted) {
      accepting.assertFor(request, reviewer);
      assignment =
          assignmentDomainService.createAssignment(
              request.getTask(), request.getTeam(), advisors, now);
      request.accept(reviewer, assignment, now);
    } else {
      denying.assertFor(request, reviewer);
      requestDomainService.denyRequest(request, reviewer, reasonOfDenial, now);
      assignment = null;
    }
    return Optional.ofNullable(assignment);
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code spaceMember} is expected to be loaded with its {@code space}.
   *   <li>0-1 queries are performed.
   * </ul>
   */
  public @Nonnull DomainCapability canRequestTask(
      @Nonnull Task task, @Nullable SpaceMember spaceMember) {
    if (spaceMember == null) return DomainCapability.ofUnavailable();
    return DomainCapability.fromDomainAssertion(getRequestingAssertion(), task, spaceMember);
  }

  @Nonnull
  BiDomainAssertion<TaskAssignmentRequest, SpaceMember> getAcceptingAssertion() {
    return accepting;
  }

  @Nonnull
  BiDomainAssertion<TaskAssignmentRequest, SpaceMember> getDenyingAssertion() {
    return denying;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code spaceMember} is expected to be loaded with its {@code space}.
   *   <li>0-1 queries are performed.
   * </ul>
   */
  private @Nonnull BiDomainAssertion<Task, SpaceMember> getRequestingAssertion() {
    return (task, requester, runner) -> {
      // FIXME [dry] duplicate logic to #getRequestCreationAssertion(), that takes a Task,
      //  SpaceMember and Team
      if (!task.getSpace().equals(requester.getSpace())) {
        runner.addException(RequestException::ofTaskAndSpaceMemberHaveDifferentSpace);
      }
      if (task.isDrafted() && !task.getCreatorUserId().equals(requester.getUserId())) {
        runner.addException(RequestException::ofOnlyDraftedTaskCreatorCanRequestAssignment);
      }
      if (!teamRepository.existsMatchingAll(
          List.of(
              spaceOfTheTeamIs(requester.getSpace()),
              teamLeaderIsTheSpaceMember(requester),
              teamIsVerified(),
              teamIsNotAssigned()))) {
        runner.addException(RequestException::ofSpaceMemberLeadsNoVerifiedAndUnassignedTeamInSpace);
      }
    };
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   *   <li>0-3 queries are performed
   * </ul>
   */
  private @Nonnull TriDomainAssertion<Task, Team, SpaceMember> getCreatingAssertion() {
    return (task, team, requester, runner) -> {
      assignmentDomainService.getTaskTeamAssignmentAssertion().runWith(task, team, runner);
      if (!task.getSpace().equals(requester.getSpace())) {
        runner.addException(RequestException::ofTaskAndSpaceMemberHaveDifferentSpace);
      }
      if (task.isDrafted() && !task.getCreatorUserId().equals(requester.getUserId())) {
        runner.addException(RequestException::ofOnlyDraftedTaskCreatorCanRequestAssignment);
      }
      if (!team.getLeaderUserId().equals(requester.getUserId())) {
        runner.addException(RequestException::ofOnlyLeaderCanRequestTaskAssignment);
      }
    };
  }
}
