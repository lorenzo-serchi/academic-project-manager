/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.statistics.distribution.UniformContinuousDistribution;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentStatus;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.events.AssignmentEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.AssignmentDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.ResourceDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.SpaceMemberDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TaskDomainService;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TeamDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
public class AssignmentGenerator {

  // parameters
  private static final int ADVISORS_PER_ASSIGNMENT_LIMIT_MAX = 5;

  // distributions
  private static final UniformContinuousDistribution ADVISORS_PER_ASSIGNMENT_LIMIT =
      UniformContinuousDistribution.of(0, ADVISORS_PER_ASSIGNMENT_LIMIT_MAX);

  private final AssignmentDomainService assignmentDomainService;
  private final AssignmentEventPublisher assignmentEventPublisher;
  private final ResourceDomainService resourceDomainService;
  private final TaskDomainService taskDomainService;
  private final TeamDomainService teamDomainService;
  private final SpaceMemberDomainService spaceMemberDomainService;

  @Inject
  AssignmentGenerator(
      @Nonnull AssignmentDomainService assignmentDomainService,
      @Nonnull AssignmentEventPublisher assignmentEventPublisher,
      @Nonnull ResourceDomainService resourceDomainService,
      @Nonnull TaskDomainService taskDomainService,
      @Nonnull TeamDomainService teamDomainService,
      @Nonnull SpaceMemberDomainService spaceMemberDomainService) {
    this.assignmentDomainService = assignmentDomainService;
    this.assignmentEventPublisher = assignmentEventPublisher;
    this.resourceDomainService = resourceDomainService;
    this.taskDomainService = taskDomainService;
    this.teamDomainService = teamDomainService;
    this.spaceMemberDomainService = spaceMemberDomainService;
  }

  public @Nonnull Assignment generateAssignment(
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull Set<SpaceMember> advisors,
      @Nonnull AssignmentModel assignmentModel,
      @Nonnull TimeRange timeRange) {
    return doGenerateAssignment(
        team, task, advisors, InstantUtils.randomBetween(timeRange), assignmentModel);
  }

  public @Nonnull Set<Assignment> generateAssignments(
      @Nonnull Set<Task> tasks,
      @Nonnull Set<Team> teams,
      @Nonnull Set<SpaceMember> availableAdvisors,
      @Nonnull AssignmentModel assignmentModel) {
    final Set<Team> assignableTeams =
        teams.stream()
            .filter(team -> teamDomainService.canAssignTeam(team).isGranted())
            .collect(Collectors.toSet());
    final Set<Assignment> assignments = new HashSet<>();
    for (Team teamToAssign : assignableTeams) {
      final Task taskToAssign =
          GenerationContext.ofDefault()
              .faker()
              .options()
              .option(
                  tasks.stream()
                      .filter(task -> taskDomainService.canAssignTask(task).isGranted())
                      .sorted(Comparator.comparing(Task::getIdNonNull))
                      .toArray(Task[]::new));
      final Set<SpaceMember> advisorsToAssign =
          availableAdvisors.stream()
              .filter(advisor -> spaceMemberDomainService.canSpaceMemberAdvise(advisor).isGranted())
              .limit((int) GenerationContext.ofDefault().sampleFrom(ADVISORS_PER_ASSIGNMENT_LIMIT))
              .collect(Collectors.toSet());
      final Assignment assignment =
          doGenerateAssignment(
              teamToAssign,
              taskToAssign,
              advisorsToAssign,
              InstantUtils.randomBetween(AppModel.getDefaultAssignmentCreationRange()),
              assignmentModel);
      assignments.add(assignment);
    }
    return assignments;
  }

  private @Nonnull Assignment doGenerateAssignment(
      @Nonnull Team team,
      @Nonnull Task task,
      @Nonnull Set<SpaceMember> advisors,
      @Nonnull Instant createdAt,
      @Nonnull AssignmentModel assignmentModel) {
    // create the assignment
    final ModelGenerator<AssignmentModel> assignmentModelGenerator =
        ModelGenerator.fromModel(assignmentModel);
    final Set<SpaceMember> availableAdvisors =
        advisors.stream()
            .filter(advisor -> spaceMemberDomainService.canSpaceMemberAdvise(advisor).isGranted())
            .collect(Collectors.toSet());
    final Assignment assignment =
        assignmentDomainService.createAssignment(task, team, availableAdvisors, createdAt);
    assignmentEventPublisher.publish(assignment.extractDomainEvents());
    // initialize its resource tree manually in the same transaction (normally -> eventually
    // consistent)
    resourceDomainService.initializeResourceTree(assignment, assignment.getSpace().getOrganizer());
    // set its progress
    assignmentDomainService.changeAssignmentProgress(
        assignment,
        assignmentModelGenerator.generateField(AssignmentModel::progress),
        InstantUtils.randomBetween(TimeRange.ofAfterOrAt(assignment.getCreatedAt())));
    assignmentEventPublisher.publish(assignment.extractDomainEvents());
    // potentially grade it
    if (assignmentModelGenerator.generateField(AssignmentModel::archived)) {
      assignmentDomainService.changeAssignmentScore(
          assignment,
          ModelGenerator.fromModel(assignmentModel).generateField(AssignmentModel::score),
          InstantUtils.randomBetween(TimeRange.ofAfterOrAt(assignment.getLastActiveAt())));
      assignmentEventPublisher.publish(assignment.extractDomainEvents());
    }
    // potentially publish it
    if (assignmentDomainService.canPublishAssignment(assignment).isGranted()
        && assignmentModelGenerator.generateField(AssignmentModel::published)) {
      assignmentDomainService.changeAssignmentStatus(
          assignment,
          AssignmentStatus.PUBLISHED,
          InstantUtils.randomBetween(
              assignment.getEndedAtNonNull(), AppModel.getDefaultAssignmentCreationRange().end()));
      assignmentEventPublisher.publish(assignment.extractDomainEvents());
    }
    assignmentEventPublisher.publish(assignment.extractDomainEvents());
    return assignment;
  }
}
