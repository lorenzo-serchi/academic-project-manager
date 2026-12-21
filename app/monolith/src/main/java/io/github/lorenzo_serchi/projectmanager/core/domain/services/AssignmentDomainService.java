/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.assignmentIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsAdvising;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification.userIsAssignedCandidate;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.userIsOrganizerOfTheSpace;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentAdvisory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class AssignmentDomainService {

  // Domain Assertions
  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   * </ul>
   */
  private static final BiDomainAssertion<Task, Team> assignmentCreation =
      (task, team, runner) -> {
        if (task.isDrafted()) {
          if (!task.getCreatorUserId().equals(team.getLeaderUserId())) {
            runner.addException(TaskException::ofDraftedTaskNotAssignable);
          } else if (!task.getSpace().getPreferences().getAllowTaskProposal()) {
            runner.addException(SpaceException::ofTaskProposalsNotAllowedInSpace);
          }
        }
        if (!team.getSpace().equals(task.getSpace())) {
          runner.addException(AssignmentException::ofTaskAndTeamHaveDifferentSpace);
        }
      };

  /**
   * <strong>Performance note</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   * </ul>
   */
  private static final BiDomainAssertion<Task, Team> taskTeamAssignment =
      (task, team, runner) -> {
        assignmentCreation.runWith(task, team, runner);
        Task.assigning.runWith(task, runner);
        Team.assigning.runWith(team, runner);
      };

  private final SpaceStatisticRepository spaceStatsRepository;
  private final AssignmentRepository assignmentRepository;
  private final SpaceRepository spaceRepository;

  public AssignmentDomainService(
      @Nonnull SpaceStatisticRepository spaceStatsRepository,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull SpaceRepository spaceRepository) {
    this.assignmentRepository = assignmentRepository;
    this.spaceRepository = spaceRepository;
    this.spaceStatsRepository = spaceStatsRepository;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   *   <li>{@code advisors} are expected to be loaded with their {@code space}.
   * </ul>
   */
  public @Nonnull Assignment createAssignment(
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull Set<SpaceMember> advisors,
      @Nonnull Instant now) {
    assignmentCreation.assertFor(task, team);
    final Assignment assignment = AssignmentFactory.initializeAssignment(task, team, advisors, now);
    for (SpaceMember advisor : advisors) {
      advisor.increaseActiveAdvisoriesCount();
    }
    task.setAssignment(assignment);
    team.setAssignment(assignment);
    assignmentRepository.add(assignment);
    spaceStatsRepository.onAssignmentEvents(assignment.getSpace(), assignment.getDomainEvents());
    return assignment;
  }

  public void changeAssignmentProgress(
      @Nonnull Assignment assignment, @Nonnull AssignmentProgress progress, @Nonnull Instant now) {
    assignment.changeProgress(progress, now);
  }

  public void changeAssignmentScore(
      @Nonnull Assignment assignment, @Nonnull AssignmentScore score, @Nonnull Instant now) {
    assignment.changeScore(score, now);
  }

  public void changeAssignmentStatus(
      @Nonnull Assignment assignment, @Nonnull AssignmentStatus status, @Nonnull Instant now) {
    if (status == AssignmentStatus.PUBLISHED) {
      assignment.publish(now);
    } else {
      throw AssignmentException.ofInvalidStateTransition();
    }
  }

  public void addAdvisorToAssignment(
      @Nonnull Assignment assignment, @Nonnull SpaceMember advisor, @Nonnull Instant now) {
    final AssignmentAdvisory advisory = assignment.addAdvisor(advisor, now);
    advisor.increaseActiveAdvisoriesCount();
    assignmentRepository.addAdvisory(advisory, Assignment.MAX_ADVISORS);
  }

  public void removeAdvisorFromAssignment(
      @Nonnull Assignment assignment, @Nonnull SpaceMember advisor, @Nonnull Instant now) {
    assignment.removeAdvisor(advisor, now);
    advisor.decreaseActiveAdvisoriesCount();
    assignmentRepository.removeAdvisory(assignment, advisor);
  }

  /**
   * <strong>Performance notes</strong>: {@code assignment} is expected to be loaded with its:
   *
   * <ul>
   *   <li>{@code task} (and its {@code creator}).
   *   <li>{@code team}.
   *   <li>{@code space}.
   * </ul>
   */
  public void tombstoneAssignment(
      @Nonnull Assignment assignment, @Nonnull Set<SpaceMember> advisors, @Nonnull Instant now) {
    if (assignment.tombstone(now)) {
      // TODO [deletion] tombstone related entities (resources, topics, etc...)
      assignment.getTask().removeAssignment();
      assignment.getTeam().removeAssignment();
      for (SpaceMember advisor : advisors) {
        advisor.decreaseActiveAdvisoriesCount();
      }
      spaceStatsRepository.onAssignmentEvents(assignment.getSpace(), assignment.getDomainEvents());
    }
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <p>1-3 queries are performed.
   *
   * <p>the {@code assignment} is expected to be loaded with its {@code space}
   */
  public boolean isUserNotParticipating(@Nonnull Assignment assignment, @Nonnull UserIdExt userId) {
    return isUserNotParticipatingInternal(
        assignment.getAssignmentId(), assignment.getSpace().getSpaceId(), userId);
  }

  /**
   * <strong>Performance note</strong>: the {@code assignment} is expected to be loaded with its
   * {@code space}.
   */
  public boolean isSpaceMemberNotParticipating(
      @Nonnull Assignment assignment, @Nonnull SpaceMember spaceMember) {
    return isUserNotParticipatingInternal(
        assignment.getAssignmentId(), assignment.getSpace().getSpaceId(), spaceMember.getUserId());
  }

  public @Nonnull DomainCapability canChangeAssignmentProgress(@Nonnull Assignment assignment) {
    return DomainCapability.fromDomainAssertion(Assignment.progressChange, assignment);
  }

  public @Nonnull DomainCapability canChangeAssignmentScore(@Nonnull Assignment assignment) {
    return DomainCapability.fromDomainAssertion(Assignment.scoreChange, assignment);
  }

  public @Nonnull DomainCapability canPublishAssignment(@Nonnull Assignment assignment) {
    return DomainCapability.fromDomainAssertion(Assignment.publishing, assignment);
  }

  public @Nonnull DomainCapability canUnpublishAssignment(@Nonnull Assignment assignment) {
    return DomainCapability.fromDomainAssertion(Assignment.unpublishing, assignment);
  }

  public @Nonnull DomainCapability canAddAdvisors(@Nonnull Assignment assignment) {
    return DomainCapability.fromDomainAssertion(Assignment.advisorsAddition, assignment);
  }

  public @Nonnull DomainCapability canRemoveAdvisors(@Nonnull Assignment assignment) {
    return DomainCapability.fromDomainAssertion(Assignment.advisorsRemoval, assignment);
  }

  public @Nonnull DomainCapability canTombstoneAssignment(@Nonnull Assignment assignment) {
    return DomainCapability.fromDomainAssertion(Assignment.tombstoning, assignment);
  }

  /**
   * <strong>Performance note</strong>:
   *
   * <ul>
   *   <li>{@code task} is expected to be loaded with its {@code space}.
   *   <li>{@code team} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public @Nonnull BiDomainAssertion<Task, Team> getTaskTeamAssignmentAssertion() {
    return taskTeamAssignment;
  }

  private boolean isUserNotParticipatingInternal(
      @Nonnull AssignmentIdExt assignmentId,
      @Nonnull SpaceIdExt spaceId,
      @Nonnull UserIdExt userId) {
    return !assignmentRepository.exists(
            userIsAssignedCandidate(userId).and(assignmentIdIs(assignmentId)))
        && !assignmentRepository.exists(userIsAdvising(userId).and(assignmentIdIs(assignmentId)))
        && !spaceRepository.exists(userIsOrganizerOfTheSpace(userId).and(spaceIdIs(spaceId)));
  }
}
