/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskFactory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskLabelAssignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskStatement;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.TaskTitle;

@ApplicationScoped
public class TaskDomainService {

  /**
   * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
   * space}.
   */
  private static final DomainAssertion<SpaceMember> taskCreation =
      (creator, runner) -> {
        SpaceStatisticType.statisticIncrease.runWith(
            creator.getSpace(), SpaceStatisticType.TOTAL_TASKS, runner);
        if (creator.getRole() != SpaceRole.ORGANIZER && creator.getRole() != SpaceRole.CANDIDATE) {
          runner.addException(
              () -> TaskException.ofCreatorMustBeOrganizerOrCandidate(creator.getRole()));
        }
      };

  private static final DomainAssertion<SpaceMember> draftedTaskCreation = taskCreation;

  private static final DomainAssertion<SpaceMember> nonDraftedTaskCreation =
      (creator, runner) -> {
        taskCreation.runWith(creator, runner);
        if (creator.getRole() != SpaceRole.ORGANIZER) {
          runner.addException(TaskException::ofNonDraftedTaskCreatableOnlyByOrganizer);
        }
      };

  private final SpaceStatisticRepository spaceStatisticRepository;
  private final TaskRepository taskRepository;

  @Inject
  public TaskDomainService(
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull TaskRepository taskRepository) {
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.taskRepository = taskRepository;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code creator} is expected to be loaded with its {@code space} (which is expected to be
   *       loaded with its {@link SpaceStatisticType#TOTAL_TASKS * TOTAL_TASKS} statistic).
   *   <li>{@code labels} are expected to be loaded with their {@code space}.
   * </ul>
   */
  public @Nonnull Task createTask(
      @Nonnull TaskTitle title,
      @Nonnull TaskStatement statement,
      boolean drafted,
      @Nonnull Set<Label> labels,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    if (drafted) {
      draftedTaskCreation.assertFor(creator);
    } else {
      nonDraftedTaskCreation.assertFor(creator);
    }
    if (!drafted && creator.getRole() != SpaceRole.ORGANIZER) {
      throw TaskException.ofNonDraftedTaskCreatableOnlyByOrganizer();
    }
    final Task task =
        TaskFactory.newTaskBuilder(title, statement, creator, now)
            .drafted(drafted)
            .labels(labels)
            .build();
    taskRepository.add(task);
    // FIXME [maintainability] instead of calling manually -> use @Observes and re-use the existing
    //  eventPublisher infra to perform transactional event listening (do everywhere)
    spaceStatisticRepository.onTaskEvents(task.getSpace(), task.getDomainEvents());
    return task;
  }

  public void changeTaskTitle(@Nonnull Task task, @Nonnull TaskTitle title, @Nonnull Instant now) {
    task.changeTitle(title, now);
  }

  public void changeTaskStatement(
      @Nonnull Task task, @Nonnull TaskStatement statement, @Nonnull Instant now) {
    task.changeStatement(statement, now);
  }

  /**
   * <strong>Performance note</strong>: {@code task} is expected to be loaded with its {@code
   * space}.
   */
  public void changeTaskDraftedStatus(@Nonnull Task task, boolean drafted) {
    if (drafted) {
      task.draft();
    } else {
      task.unDraft();
    }
    // FIXME [maintainability] instead of calling manually -> use @Observes and re-use the existing
    //  eventPublisher infra to perform transactional event listening (do everywhere)
    spaceStatisticRepository.onTaskEvents(task.getSpace(), task.getDomainEvents());
  }

  /**
   * <strong>Performance note</strong>:
   *
   * <ul>
   *   <li>the {@code task} is expected to be loaded with its {@code space}.
   *   <li>the {@code label} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public void addLabel(@Nonnull Task task, @Nonnull Label label, @Nonnull Instant now) {
    final TaskLabelAssignment taskLabelAssignment = task.addLabel(label, now);
    taskRepository.addTaskLabelAssignment(taskLabelAssignment, Task.MAX_LABELS);
  }

  public void removeLabel(@Nonnull Task task, @Nonnull Label label, @Nonnull Instant now) {
    task.removeLabel(label, now);
    taskRepository.removeTaskLabelAssignment(task, label);
  }

  /**
   * <strong>Performance notes</strong>: {@code task} is expected to be loaded with its {@code
   * space}.
   */
  public void tombstoneTask(@Nonnull Task task, @Nonnull Instant now) {
    if (task.tombstone(now)) {
      spaceStatisticRepository.onTaskEvents(task.getSpace(), task.getDomainEvents());
    }
  }

  /**
   * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
   * space}.
   */
  public @Nonnull DomainCapability canCreateDraftedTask(@Nullable SpaceMember creator) {
    return creator == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(draftedTaskCreation, creator);
  }

  /**
   * <strong>Performance note</strong>: {@code creator} is expected to be loaded with its {@code
   * space}.
   */
  public @Nonnull DomainCapability canCreateNonDraftedTask(@Nullable SpaceMember creator) {
    return creator == null
        ? DomainCapability.ofUnavailable()
        : DomainCapability.fromDomainAssertion(nonDraftedTaskCreation, creator);
  }

  public @Nonnull DomainCapability canChangeTaskTitle(@Nonnull Task task) {
    return DomainCapability.fromDomainAssertion(Task.titleChange, task);
  }

  public @Nonnull DomainCapability canChangeTaskStatement(@Nonnull Task task) {
    return DomainCapability.fromDomainAssertion(Task.statementChange, task);
  }

  public @Nonnull DomainCapability canDraftTask(@Nonnull Task task) {
    return DomainCapability.fromDomainAssertion(Task.drafting, task);
  }

  public @Nonnull DomainCapability canUnDraftTask(@Nonnull Task task) {
    return DomainCapability.fromDomainAssertion(Task.unDrafting, task);
  }

  public @Nonnull DomainCapability canAddLabelsToTask(@Nonnull Task task) {
    return DomainCapability.fromDomainAssertion(Task.labelAddition, task);
  }

  public @Nonnull DomainCapability canRemoveLabelsFromTask(@Nonnull Task task) {
    return DomainCapability.fromDomainAssertion(Task.labelRemoval, task);
  }

  public @Nonnull DomainCapability canTombstoneTask(@Nonnull Task task) {
    return DomainCapability.fromDomainAssertion(Task.tombstoning, task);
  }

  public @Nonnull DomainCapability canAssignTask(@Nonnull Task task) {
    return DomainCapability.fromDomainAssertion(Task.assigning, task);
  }

  public @Nonnull DomainCapability canRemoveAssignmentFromTask(@Nonnull Task task) {
    return DomainCapability.fromDomainAssertion(Task.unAssigning, task);
  }
}
