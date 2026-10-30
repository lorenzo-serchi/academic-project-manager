/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.statistics.distribution.UniformContinuousDistribution;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.events.AssignmentEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.AssignmentDomainService;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.SpaceMemberDomainService;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.TaskDomainService;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.TeamDomainService;
import org.codeberg.lorenzosm.projectmanager.util.testdata.AppModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.InstantUtils;

@ApplicationScoped
public class AssignmentGenerator {

  // parameters
  private static final int ADVISORS_PER_ASSIGNMENT_LIMIT_MAX = 5;

  // distributions
  private static final UniformContinuousDistribution ADVISORS_PER_ASSIGNMENT_LIMIT =
      UniformContinuousDistribution.of(0, ADVISORS_PER_ASSIGNMENT_LIMIT_MAX);

  private final AssignmentDomainService assignmentDomainService;
  private final AssignmentEventPublisher assignmentEventPublisher;
  private final TaskDomainService taskDomainService;
  private final TeamDomainService teamDomainService;
  private final SpaceMemberDomainService spaceMemberDomainService;

  @Inject
  AssignmentGenerator(
      @Nonnull AssignmentDomainService assignmentDomainService,
      @Nonnull AssignmentEventPublisher assignmentEventPublisher,
      @Nonnull TaskDomainService taskDomainService,
      @Nonnull TeamDomainService teamDomainService,
      @Nonnull SpaceMemberDomainService spaceMemberDomainService) {
    this.assignmentDomainService = assignmentDomainService;
    this.assignmentEventPublisher = assignmentEventPublisher;
    this.taskDomainService = taskDomainService;
    this.teamDomainService = teamDomainService;
    this.spaceMemberDomainService = spaceMemberDomainService;
  }

  public @Nonnull Set<Assignment> generateAssignments(
      @Nonnull Set<Task> tasks,
      @Nonnull Set<Team> teams,
      @Nonnull Set<SpaceMember> availableAdvisors) {
    final Set<Team> assignableTeams =
        teams.stream()
            .filter(team -> teamDomainService.canAssignTeam(team).isGranted())
            .collect(Collectors.toSet());
    final Set<Assignment> assignments = new HashSet<>();
    for (Team teamToAssign : assignableTeams) {
      tasks.stream()
          .filter(task -> taskDomainService.canAssignTask(task).isGranted())
          .findAny()
          .ifPresent(
              taskToAssign -> {
                final Set<SpaceMember> advisorsToAssign =
                    availableAdvisors.stream()
                        .filter(
                            advisor ->
                                spaceMemberDomainService.canSpaceMemberAdvise(advisor).isGranted())
                        .limit(
                            (int)
                                GenerationContext.ofDefault()
                                    .sampleFrom(ADVISORS_PER_ASSIGNMENT_LIMIT))
                        .collect(Collectors.toSet());
                final Assignment assignment =
                    assignmentDomainService.createAssignment(
                        taskToAssign,
                        teamToAssign,
                        advisorsToAssign,
                        InstantUtils.randomBetween(AppModel.getDefaultAssignmentCreationRange()));
                assignmentEventPublisher.publish(assignment.extractDomainEvents());
                assignments.add(assignment);
              });
    }
    return assignments;
  }
}
