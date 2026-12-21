/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;

public class TaskException extends DomainException {

  private final TaskError taskError;

  private TaskException(@Nonnull TaskError taskError, Serializable... args) {
    super(taskError, args);
    this.taskError = taskError;
  }

  public static @Nonnull TaskException ofNotFound(@Nonnull TaskIdExt taskId) {
    return new TaskException(TaskError.NOT_FOUND, taskId.toString());
  }

  public static @Nonnull TaskException ofNotFound(@Nonnull String taskIdString) {
    return new TaskException(TaskError.NOT_FOUND, taskIdString);
  }

  public static @Nonnull TaskException ofTaskWithTitleAlreadyExists() {
    return new TaskException(TaskError.EXISTS_WITH_TITLE);
  }

  public static @Nonnull TaskException ofAlreadyTombstoned() {
    return new TaskException(TaskError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull TaskException ofAlreadyDrafted() {
    return new TaskException(TaskError.ALREADY_DRAFTED);
  }

  public static @Nonnull TaskException ofAlreadyUndrafted() {
    return new TaskException(TaskError.ALREADY_UNDRAFTED);
  }

  public static @Nonnull TaskException ofAlreadyAssigned() {
    return new TaskException(TaskError.ALREADY_ASSIGNED);
  }

  public static @Nonnull TaskException ofAlreadyAvailable() {
    return new TaskException(TaskError.ALREADY_AVAILABLE);
  }

  public static @Nonnull TaskException ofDraftedTaskNotAssignable() {
    return new TaskException(TaskError.DRAFTED_NOT_ASSIGNABLE);
  }

  public static @Nonnull TaskException ofTitleNotChangeableForAssignedTask() {
    return new TaskException(TaskError.ASSIGNED_TITLE_NOT_CHANGEABLE);
  }

  public static @Nonnull TaskException ofStatementNotChangeableForAssignedTask() {
    return new TaskException(TaskError.ASSIGNED_STATEMENT_NOT_CHANGEABLE);
  }

  public static @Nonnull TaskException ofDraftedStatusNotChangeableForAssignedTask() {
    return new TaskException(TaskError.ASSIGNED_DRAFTED_STATUS_NOT_CHANGEABLE);
  }

  public static @Nonnull TaskException ofCreatorMustBeOrganizerOrCandidate(
      @Nonnull SpaceRole invalidRole) {
    return new TaskException(TaskError.CREATABLE_ONLY_BY_ORGANIZER_OR_CANDIDATE, invalidRole);
  }

  public static @Nonnull TaskException ofCreatorMustBelongToSpaceOfTask() {
    return new TaskException(TaskError.CREATOR_DIFFERENT_SPACE);
  }

  public static @Nonnull TaskException ofNonDraftedTaskCreatableOnlyByOrganizer() {
    return new TaskException(TaskError.NON_DRAFTED_CREATABLE_ONLY_BY_ORGANIZER);
  }

  public static @Nonnull TaskException ofLabelAlreadyAssigned() {
    return new TaskException(TaskError.LABEL_ALREADY_ASSIGNED);
  }

  public static @Nonnull TaskException ofLabelsLimitReached(int labelsLimit) {
    return new TaskException(TaskError.LABELS_LIMIT_REACHED, labelsLimit);
  }

  public static @Nonnull TaskException ofLabelAndTaskBelongToDifferentSpaces() {
    return new TaskException(TaskError.LABEL_DIFFERENT_SPACE);
  }

  @Override
  public @Nonnull TaskError domainError() {
    return taskError;
  }

  /** Errors that may occur in the context of a task. */
  public enum TaskError implements DomainError {
    /** The task could not be found. */
    NOT_FOUND("task.not_found"),

    /** A task with the provided title already exists in the space. */
    EXISTS_WITH_TITLE("task.exists_with_title"),

    /** The task is already tombstoned. */
    ALREADY_TOMBSTONED("task.already_tombstoned"),

    /** An attempt to draft an already drafted task was made. */
    ALREADY_DRAFTED("task.already_drafted"),

    /** An attempt to un-draft an already un-drafted task was made. */
    ALREADY_UNDRAFTED("task.already_undrafted"),

    /** An assigned task cannot be assigned to another team. */
    ALREADY_ASSIGNED("task.already_assigned"),

    /** Task is already available. */
    ALREADY_AVAILABLE("task.already_available"),

    /** A drafted task not created by the team leader is not assignable. */
    DRAFTED_NOT_ASSIGNABLE("task.drafted.not_assignable"),

    /** Cannot change the title of a task that has been assigned. */
    ASSIGNED_TITLE_NOT_CHANGEABLE("task.assigned.title_not_changeable"),

    /** Cannot change the statement of a task that has been assigned. */
    ASSIGNED_STATEMENT_NOT_CHANGEABLE("task.assigned.statement_not_changeable"),

    /** Cannot change the drafted status of a task that has been assigned. */
    ASSIGNED_DRAFTED_STATUS_NOT_CHANGEABLE("task.assigned.cannot_change_drafted_status"),

    /** Creator of a task must be an organizer or a candidate in the task's target space. */
    CREATABLE_ONLY_BY_ORGANIZER_OR_CANDIDATE("task.creator.must_be_organizer_or_candidate"),

    /** Creator of the task must be a space member of the target space of the task. */
    CREATOR_DIFFERENT_SPACE("task.creator.must_belong_to_space_of_task"),

    /** The creator of a non-drafted task must be an organizer in the task's space. */
    NON_DRAFTED_CREATABLE_ONLY_BY_ORGANIZER("task.non_drafted.creatable_only_by_organizer"),

    /** A label has already been assigned to the task. */
    LABEL_ALREADY_ASSIGNED("task.label_already_assigned"),

    /** The limit for the number of assignable labels to a task has been reached. */
    LABELS_LIMIT_REACHED("task.labels_limit_reached"),

    /** The label and task belong to different spaces. */
    LABEL_DIFFERENT_SPACE("task.label_and_task_belong_to_different_spaces");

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
