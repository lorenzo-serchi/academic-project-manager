/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.task.TaskFactory;
import org.codeberg.lorenzosm.core.domain.model.task.TaskRepository;
import org.codeberg.lorenzosm.core.domain.model.task.TaskStatement;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskException;
import org.codeberg.lorenzosm.core.domain.model.task.exceptions.TaskExistsException;

// FIXME: [Clean Architecture] this should be an adapter to a port.
@Dependent
public class TaskDomainService {

  private final TaskRepository taskRepository;
  private final SpaceMemberRepository spaceMemberRepository;

  @Inject
  public TaskDomainService(
      @Nonnull TaskRepository taskRepository,
      @Nonnull SpaceMemberRepository spaceMemberRepository) {
    this.taskRepository = taskRepository;
    this.spaceMemberRepository = spaceMemberRepository;
  }

  public @Nonnull Task createTask(
      @Nonnull Space space,
      @Nonnull TaskTitle title,
      @Nonnull TaskStatement statement,
      boolean drafted,
      @Nonnull Set<Label> labels,
      @Nonnull SpaceMember creator) {
    if (taskRepository.existsByTitle(title)) {
      throw TaskExistsException.ofTaskTitle(title);
    }
    if (!drafted && creator.getRole() != SpaceRole.ORGANIZER) {
      throw TaskException.ofNonOrganizerCannotCreateNonDraftedTask();
    }
    if (creator.getRole() != SpaceRole.ORGANIZER && creator.getRole() != SpaceRole.CANDIDATE) {
      throw TaskException.ofCreatorMustBeOrganizerOrCandidate(creator.getRole());
    }
    if (!spaceMemberRepository.isMemberOfSpace(creator.getUserId(), space.getSpaceId())) {
      throw TaskException.ofCreatorMustBelongToTaskSpace();
    }

    return TaskFactory.initializeTask(space, title, statement, creator)
        .drafted(drafted)
        .labels(labels)
        .build();
  }

  public void addLabel(@Nonnull Task task, @Nonnull Label label) {
    if (task.getSpace().equals(label.getSpace())) {
      throw TaskException.ofLabelAndTaskHaveDifferentSpace();
    }
    task.addLabel(label);
  }
}
