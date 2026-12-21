/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.request;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.request.events.RequestEventFactory.taskAssignmentRequested;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_TASK_ASSIGNMENT_REQUEST_REVIEWED_AT_TEAM_ID_TASK_ID,
            columnNames = {"reviewed_at", "team_id", "task_id"}))
public class TaskAssignmentRequest extends Request {

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Team team;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Task task;

  @OneToOne(fetch = FetchType.LAZY)
  private Assignment assignment;

  protected TaskAssignmentRequest() {}

  private TaskAssignmentRequest(
      @Nonnull RequestIdExt requestId,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Team team,
      @Nonnull Task task,
      @Nonnull Instant now) {
    super(requestId, RequestType.TASK_ASSIGNMENT, task.getSpace(), message, requester, now);
    this.team = Objects.requireNonNull(team);
    this.task = Objects.requireNonNull(task);
    this.assignment = null;
  }

  /**
   * <strong>Performance note</strong>: {@code task} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull TaskAssignmentRequest of(
      @Nonnull RequestIdExt requestId,
      @Nonnull RequestMessage message,
      @Nonnull SpaceMember requester,
      @Nonnull Task task,
      @Nonnull Team team,
      @Nonnull Instant now) {
    final TaskAssignmentRequest request =
        new TaskAssignmentRequest(requestId, message, requester, team, task, now);
    request.raiseEvent(taskAssignmentRequested(request, now));
    return request;
  }

  /** <strong>Performance note</strong>: {@code requester} is expected to be loaded. */
  public void accept(
      @Nonnull SpaceMember reviewer, @Nonnull Assignment assignment, @Nonnull Instant now) {
    super.accept(reviewer, now);
    this.assignment = assignment;
  }

  public @Nonnull Team getTeam() {
    return team;
  }

  public @Nonnull Task getTask() {
    return task;
  }

  public @Nullable Assignment getAssignment() {
    return assignment;
  }

  public enum TaskAssignmentRequestLoadableField implements EntityLoadableField {
    TEAM,
    TASK,
    ASSIGNMENT
  }
}
