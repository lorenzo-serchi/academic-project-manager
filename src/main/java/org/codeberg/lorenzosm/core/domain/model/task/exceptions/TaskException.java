/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;

public class TaskException extends DomainException {

  @Serial private static final long serialVersionUID = 7727895337994889801L;

  private TaskException(@Nonnull TaskError taskError, Serializable... args) {
    super(taskError, args);
  }

  private TaskException(@Nonnull TaskError taskError) {
    super(taskError);
  }

  public static TaskException ofAssignedTaskNotModifiable() {
    return new TaskException(TaskError.ASSIGNED_TASK_NOT_MODIFIABLE);
  }

  public static TaskException ofCreatorMustBeOrganizerOrCandidate(@Nonnull SpaceRole invalidRole) {
    return new TaskException(TaskError.CREATOR_MUST_BE_ORGANIZER_OR_CANDIDATE, invalidRole);
  }

  public static TaskException ofNonOrganizerCannotCreateNonDraftedTask() {
    return new TaskException(TaskError.NON_ORGANIZER_CANNOT_CREATE_NON_DRAFTED_TASK);
  }

  public static TaskException ofCreatorMustBelongToTaskSpace() {
    return new TaskException(TaskError.CREATOR_MUST_BELONG_TO_SPACE_OF_TASK);
  }

  /** Errors that may occur in the context of a task. */
  public enum TaskError implements DomainError {
    /** Cannot modify a task that has been assigned. */
    ASSIGNED_TASK_NOT_MODIFIABLE("task.assigned.not_modifiable"),

    /** Creator of a task must be an organizer or a candidate in the task's target space. */
    CREATOR_MUST_BE_ORGANIZER_OR_CANDIDATE("task.creator.must_be_organizer_or_candidate"),

    /** Creator of the task must be a space member of the target space of the task. */
    CREATOR_MUST_BELONG_TO_SPACE_OF_TASK("task.creator.must_belong_to_space_of_task"),

    /** The creator of a non-drafted task must be an organizer in the task's space. */
    NON_ORGANIZER_CANNOT_CREATE_NON_DRAFTED_TASK(
        "task.creator_role.for_drafted_task.must_be_organizer");

    private final String errorId;

    TaskError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
