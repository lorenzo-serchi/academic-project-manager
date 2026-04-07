/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentProgress;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskException;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskException.TaskError;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.services.AssignmentDomainService;
import org.codeberg.lorenzosm.testsupport.factories.DomainServiceFactory;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.TaskGenerator;
import org.instancio.Instancio;
import org.instancio.junit.InstancioExtension;

/**
 * Utility class to create tasks. Requires a transaction to be active.
 *
 * <p><Strong>Warning:</Strong> The generation is based on the random seed set by Instancio. For
 * reproducibility during JUnit tests it is suggested to use this alongside Instancio's JUnit
 * extension: {@link InstancioExtension}.
 */
@Dependent
public class TaskSeeder {

  private static final int DEFAULT_TASK_COUNT = 10;
  private final AssignmentDomainService assignmentDomainService;
  private final TaskRepository taskRepository;
  private int taskCount;

  @Inject
  TaskSeeder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    this(newBuilder(em, repositoryConfig));
  }

  private TaskSeeder(@Nonnull Builder builder) {
    assignmentDomainService = builder.assignmentDomainService;
    taskRepository = builder.taskRepository;
    taskCount = builder.taskCount;
  }

  public static Builder newBuilder(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new Builder(em, repositoryConfig);
  }

  /** Creates (and persists) a task with the space's organizer as creator. */
  public @Nonnull Task createTask(@Nonnull Space space) {
    final Task task = TaskGenerator.generateTask(space, space.getOrganizer());
    taskRepository.add(task);
    return task;
  }

  public @Nonnull Set<Task> createTasks(
      @Nonnull Set<Space> spaces,
      @Nonnull Set<Team> teams,
      @Nonnull Set<SpaceMember> advisors,
      @Nonnull Set<Label> labels) {
    final Faker faker = FakerFactory.fromInstancio();
    final Set<Task> tasks = new HashSet<>();
    for (Space space : spaces) {
      // fetch the (verified) teams, advisors, and labels that belong to the space
      final List<Team> spaceTeams = new ArrayList<>();
      for (Team team : teams) {
        if (team.getSpace().equals(space) && team.isVerified()) {
          spaceTeams.add(team);
        }
      }
      final Set<SpaceMember> spaceAdvisors =
          advisors.stream().filter(a -> a.getSpace().equals(space)).collect(Collectors.toSet());
      final Set<Label> spaceLabels =
          labels.stream().filter(l -> l.getSpace().equals(space)).collect(Collectors.toSet());

      // create tasks
      final Set<Task> spaceTasks =
          TaskGenerator.generateTasks(
              Collections.singleton(space),
              space.getOrganizer(),
              faker.number().numberBetween(taskCount / 2, taskCount));

      for (Task spaceTask : spaceTasks) {
        // add some labels to each task
        for (Label label : spaceLabels) {
          if (faker.bool().bool()) {
            try {
              spaceTask.addLabel(label);
            } catch (TaskException e) {
              if (e.domainError() == TaskError.LABEL_LIMIT_REACHED) {
                break;
              } else {
                throw e;
              }
            }
          }
        }
        if (!spaceTask.isDrafted() && !spaceTeams.isEmpty()) {
          // assign unassigned tasks to a random team and advisors
          final Team assignedTeam = spaceTeams.removeFirst();
          final Set<SpaceMember> assignedAdvisors =
              spaceAdvisors.stream()
                  .filter(SpaceMember::canAdvise)
                  .filter(a -> faker.bool().bool())
                  .collect(Collectors.toSet());
          final Assignment assignment =
              assignmentDomainService.assignTask(spaceTask, assignedTeam, assignedAdvisors);
          // set a random progress
          assignment.updateProgress(Instancio.of(AssignmentProgress.class).create());
        }
      }
      tasks.addAll(spaceTasks);
      taskRepository.addAll(spaceTasks);
    }
    return tasks;
  }

  public static final class Builder {

    private final AssignmentDomainService assignmentDomainService;
    private final TaskRepository taskRepository;
    private int taskCount = DEFAULT_TASK_COUNT;

    private Builder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
      taskRepository = RepositoryFactory.taskRepository(em, repositoryConfig);
      assignmentDomainService = DomainServiceFactory.assignmentDomainService(em, repositoryConfig);
    }

    public Builder taskCount(int taskCount) {
      this.taskCount = taskCount;
      return this;
    }

    public TaskSeeder build() {
      return new TaskSeeder(this);
    }
  }
}
