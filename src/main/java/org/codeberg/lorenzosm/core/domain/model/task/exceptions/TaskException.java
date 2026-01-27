/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.task.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;

public class TaskException extends DomainException {

  @Serial
  private static final long serialVersionUID = 7727895337994889801L;

  private final TaskError taskError;

  private TaskException(@Nonnull TaskError taskError, Serializable... args) {
    super(taskError, args);
    this.taskError = taskError;
  }

  private TaskException(@Nonnull TaskError taskError) {
    super(taskError);
    this.taskError = taskError;
  }

  @Override
  public @Nonnull TaskError domainError() {
    return taskError;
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

  public static TaskException ofLabelAlreadyAssigned(@Nonnull LabelId labelId) {
    return new TaskException(TaskError.LABEL_ALREADY_ASSIGNED, labelId.asString());
  }

  public static TaskException ofLabelLimitReached(int labelLimit) {
    return new TaskException(TaskError.LABEL_LIMIT_REACHED, labelLimit);
  }

  public static TaskException ofLabelAndTaskHaveDifferentSpace() {
    return new TaskException(TaskError.LABEL_AND_TASK_HAVE_DIFFERENT_SPACE);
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
        "task.creator_role.for_drafted_task.must_be_organizer"),

    /** A label has already been assigned to the task. */
    LABEL_ALREADY_ASSIGNED("task.label_already_assigned"),

    /** The limit for the number of assignable labels to a task has been reached. */
    LABEL_LIMIT_REACHED("task.label_limit_reached"),

    /** The label and task belong to different spaces. */
    LABEL_AND_TASK_HAVE_DIFFERENT_SPACE("task.label_and_task_have_different_space");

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
