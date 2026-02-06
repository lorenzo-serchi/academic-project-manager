/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

import static org.codeberg.lorenzosm.core.domain.model.request.events.RequestEventFactory.taskAssignmentRequested;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId_;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId_;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

@Entity
public class TaskAssignmentRequest extends Request {

  @Embedded private @NotNull TeamId teamId;

  @Embedded
  @AttributeOverride(name = TaskId_.ID, column = @Column(name = "task_id_ext"))
  private @NotNull TaskId taskId;

  @Embedded
  @AttributeOverride(name = AssignmentId_.ID, column = @Column(name = "assignment_id_ext"))
  private AssignmentId assignmentId;

  protected TaskAssignmentRequest() {}

  private TaskAssignmentRequest(
      @Nonnull RequestId requestId,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull TeamId teamId,
      @Nonnull TaskId taskId) {
    super(requestId, RequestType.TASK_ASSIGNMENT, space, message, requester);
    this.teamId = Objects.requireNonNull(teamId);
    this.taskId = Objects.requireNonNull(taskId);
  }

  public static @Nonnull TaskAssignmentRequest of(
      @Nonnull RequestId requestId,
      @Nonnull Space space,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull TeamId teamId,
      @Nonnull TaskId taskId,
      @Nonnull TaskTitle taskTitle) {
    final TaskAssignmentRequest request =
        new TaskAssignmentRequest(requestId, space, message, requester, teamId, taskId);
    request.raiseEvent(
        taskAssignmentRequested(
            requestId,
            space.getSpaceId(),
            space.getName(),
            message,
            requester.getUserId(),
            teamId,
            taskId,
            taskTitle));
    return request;
  }

  public void accept(@Nonnull SpaceMember reviewer, @Nonnull AssignmentId assignmentId) {
    super.accept(reviewer);
    this.assignmentId = assignmentId;
  }

  public @Nonnull TeamId getTeamId() {
    return teamId;
  }

  public @Nonnull TaskId getTaskId() {
    return taskId;
  }

  public @Nullable AssignmentId getAssignmentId() {
    return assignmentId;
  }
}
