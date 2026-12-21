/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.util.testdata.AppModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.AssignmentGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AssignmentModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TaskModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamMemberModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TeamModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
@Transactional
public class AssignmentSeeder {

  private static final int DEFAULT_ASSIGNMENTS_COUNT = 5;
  // FIXME [clean-architecture] move to AssignmentModel
  private static final int DEFAULT_ADVISORS_COUNT = 2;

  private final AssignmentGenerator assignmentGenerator;
  private final TaskSeeder taskSeeder;
  private final TeamSeeder teamSeeder;
  private final SpaceSeeder spaceSeeder;
  private final SpaceMemberSeeder spaceMemberSeeder;

  @Inject
  AssignmentSeeder(
      @Nonnull AssignmentGenerator assignmentGenerator,
      @Nonnull TaskSeeder taskSeeder,
      @Nonnull TeamSeeder teamSeeder,
      @Nonnull SpaceSeeder spaceSeeder,
      @Nonnull SpaceMemberSeeder spaceMemberSeeder) {
    this.assignmentGenerator = assignmentGenerator;
    this.taskSeeder = taskSeeder;
    this.teamSeeder = teamSeeder;
    this.spaceSeeder = spaceSeeder;
    this.spaceMemberSeeder = spaceMemberSeeder;
  }

  public @Nonnull Assignment createAssignment(@Nonnull AssignmentModel assignmentModel) {
    final Team team =
        teamSeeder.createTeamWithCollaborators(TeamModel.ofVerified(), TeamMemberModel.ofDefault());
    return doCreateAssignment(team, assignmentModel);
  }

  public @Nonnull Assignment createAssignment(
      @Nonnull AssignmentModel assignmentModel, @Nonnull TimeRange timeRange) {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    return GenerationContext.ofDefault()
        .faker()
        .options()
        .option(
            doCreateAssignments(space, assignmentModel, timeRange, 1).stream()
                .sorted(Comparator.comparing(Assignment::getIdNonNull))
                .toArray(Assignment[]::new));
  }

  public @Nonnull Assignment createAssignment(
      @Nonnull Space space, @Nonnull AssignmentModel assignmentModel) {
    final SpaceMember teamLeader =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());
    return doCreateAssignment(teamLeader, assignmentModel, DEFAULT_ADVISORS_COUNT);
  }

  public @Nonnull Assignment createAssignment(
      @Nonnull Space space, @Nonnull AssignmentModel assignmentModel, int advisorsCount) {
    final SpaceMember teamLeader =
        spaceMemberSeeder.createSpaceMember(space, SpaceMemberModel.ofCandidate());
    return doCreateAssignment(teamLeader, assignmentModel, advisorsCount);
  }

  public @Nonnull Assignment createAssignment(
      @Nonnull Team team, @Nonnull AssignmentModel assignmentModel) {
    return doCreateAssignment(team, assignmentModel);
  }

  public @Nonnull Assignment createAssignment(@Nonnull Team team) {
    return doCreateAssignment(team, AssignmentModel.ofDefault());
  }

  public @Nonnull Assignment createAssignment(@Nonnull Task task) {
    return doCreateAssignment(task, AssignmentModel.ofDefault());
  }

  public @Nonnull Assignment createAssignment(
      @Nonnull SpaceMember teamLeader, @Nonnull AssignmentModel assignmentModel) {
    return doCreateAssignment(teamLeader, assignmentModel, DEFAULT_ADVISORS_COUNT);
  }

  public @Nonnull Set<Assignment> createAssignments() {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    return doCreateAssignments(space, AssignmentModel.ofDefault());
  }

  public @Nonnull Set<Assignment> createAssignments(@Nonnull AssignmentModel assignmentModel) {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    return doCreateAssignments(space, assignmentModel);
  }

  public @Nonnull Set<Assignment> createAssignments(@Nonnull TimeRange timeRange) {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    return doCreateAssignments(space, AssignmentModel.ofDefault(), timeRange);
  }

  public @Nonnull Set<Assignment> createAssignments(@Nonnull Space space) {
    return doCreateAssignments(space, AssignmentModel.ofDefault());
  }

  public @Nonnull Set<Assignment> createAssignments(
      @Nonnull Space space, @Nonnull TimeRange timeRange) {
    return doCreateAssignments(space, AssignmentModel.ofDefault(), timeRange);
  }

  public @Nonnull Set<Assignment> createAssignments(
      @Nonnull Space space, @Nonnull AssignmentModel assignmentModel) {
    return doCreateAssignments(space, assignmentModel);
  }

  public @Nonnull Set<Assignment> createAssignments(int count) {
    final Space space = spaceSeeder.createSpace(SpaceModel.ofJoinable());
    return doCreateAssignments(
        space, AssignmentModel.ofDefault(), AppModel.getDefaultAssignmentCreationRange(), count);
  }

  public @Nonnull Set<Assignment> createAssignments(
      @Nonnull Space space, @Nonnull AssignmentModel assignmentModel, int count) {
    return doCreateAssignments(
        space, assignmentModel, AppModel.getDefaultAssignmentCreationRange(), count);
  }

  public @Nonnull Set<Assignment> createAssignments(
      @Nonnull Set<Task> tasks,
      @Nonnull Set<Team> teams,
      @Nonnull Set<SpaceMember> availableAdvisors) {
    return assignmentGenerator.generateAssignments(
        tasks, teams, availableAdvisors, AssignmentModel.ofDefault());
  }

  public @Nonnull Set<Assignment> createAssignments(@Nonnull Set<Team> teams) {
    return teams.stream()
        .map(team -> {
          final Space space = team.getSpace();
          final Task task = taskSeeder.createTask(space.getOrganizer(), TaskModel.ofNotDrafted());
          return assignmentGenerator.generateAssignment(
              task,
              team,
              emptySet(),
              AssignmentModel.ofDefault(),
              AppModel.getDefaultAssignmentCreationRange());
        })
        .collect(Collectors.toSet());
  }

  private @Nonnull Assignment doCreateAssignment(
      @Nonnull Team team, @Nonnull AssignmentModel assignmentModel) {
    final Space space = team.getSpace();
    final Task task = taskSeeder.createTask(space.getOrganizer(), TaskModel.ofNotDrafted());
    final Set<SpaceMember> advisors =
        spaceMemberSeeder.createSpaceMembers(
            space, SpaceMemberModel.ofAvailableAdvisor(), DEFAULT_ADVISORS_COUNT);
    return assignmentGenerator.generateAssignment(
        task, team, advisors, assignmentModel, AppModel.getDefaultAssignmentCreationRange());
  }

  private @Nonnull Assignment doCreateAssignment(
      @Nonnull Task task, @Nonnull AssignmentModel assignmentModel) {
    final Space space = task.getSpace();
    final Team team = teamSeeder.createTeam(task.getSpace(), TeamModel.ofVerified());
    final Set<SpaceMember> advisors =
        spaceMemberSeeder.createSpaceMembers(
            space, SpaceMemberModel.ofAvailableAdvisor(), DEFAULT_ADVISORS_COUNT);
    return assignmentGenerator.generateAssignment(
        task, team, advisors, assignmentModel, AppModel.getDefaultAssignmentCreationRange());
  }

  private @Nonnull Assignment doCreateAssignment(
      @Nonnull SpaceMember teamLeader,
      @Nonnull AssignmentModel assignmentModel,
      int advisorsCount) {
    final Space space = teamLeader.getSpace();
    final Team team =
        teamSeeder.createTeamWithCollaborators(
            teamLeader, TeamModel.ofVerified(), TeamMemberModel.ofDefault());
    final Task task = taskSeeder.createTask(space.getOrganizer(), TaskModel.ofNotDrafted());
    final Set<SpaceMember> advisors =
        spaceMemberSeeder.createSpaceMembers(
            space, SpaceMemberModel.ofAvailableAdvisor(), advisorsCount);
    return assignmentGenerator.generateAssignment(
        task, team, advisors, assignmentModel, AppModel.getDefaultAssignmentCreationRange());
  }

  private @Nonnull Set<Assignment> doCreateAssignments(
      @Nonnull Space space, @Nonnull AssignmentModel assignmentModel) {
    return doCreateAssignments(
        space,
        assignmentModel,
        TimeRange.of(space.getCreatedAt(), AppModel.getDefaultAssignmentCreationRange().end()),
        DEFAULT_ASSIGNMENTS_COUNT);
  }

  private @Nonnull Set<Assignment> doCreateAssignments(
      @Nonnull Space space,
      @Nonnull AssignmentModel assignmentModel,
      @Nonnull TimeRange timeRange) {
    return doCreateAssignments(space, assignmentModel, timeRange, DEFAULT_ASSIGNMENTS_COUNT);
  }

  private @Nonnull Set<Assignment> doCreateAssignments(
      @Nonnull Space space,
      @Nonnull AssignmentModel assignmentModel,
      @Nonnull TimeRange timeRange,
      int count) {
    // create tasks
    final Set<Task> tasks =
        taskSeeder.createTasks(space.getOrganizer(), TaskModel.ofNotDrafted(), timeRange, count);
    // create some advisors (same amount as there are tasks)
    final Set<SpaceMember> advisors =
        spaceMemberSeeder.createSpaceMembers(
            space, SpaceMemberModel.ofAvailableAdvisor(), timeRange, count);
    final Set<Assignment> assignments = new HashSet<>();
    // for each task...
    for (Task task : tasks) {
      // ...create a team
      final Team team =
          teamSeeder.createTeam(
              space, TeamModel.ofVerified(), TeamMemberModel.ofDefault(), timeRange);
      // ... and assign it
      assignments.add(
          assignmentGenerator.generateAssignment(
              task,
              team,
              advisors,
              assignmentModel,
              TimeRange.of(
                  team.getVerifiedAt().isAfter(task.getCreatedAt())
                      ? team.getVerifiedAt()
                      : task.getCreatedAt(),
                  timeRange.end())));
    }
    return assignments;
  }
}
