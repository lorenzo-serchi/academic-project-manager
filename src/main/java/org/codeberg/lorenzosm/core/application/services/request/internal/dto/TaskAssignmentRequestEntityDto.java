/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.request.internal.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class TaskAssignmentRequestEntityDto extends RequestEntityDto {

  private final TeamId teamId;
  private final TaskId taskId;
  private final AssignmentId assignmentId;

  private <B extends Builder<B>> TaskAssignmentRequestEntityDto(@Nonnull Builder<B> builder) {
    super(builder);
    teamId = builder.teamId;
    taskId = builder.taskId;
    assignmentId = builder.assignmentId;
  }

  public static <B extends Builder<B>> Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nullable TeamId teamId() {
    return teamId;
  }

  public @Nullable TaskId taskId() {
    return taskId;
  }

  public @Nullable AssignmentId assignmentId() {
    return assignmentId;
  }

  public static class Builder<B extends Builder<B>> extends RequestEntityDto.Builder<B> {

    private TeamId teamId;
    private TaskId taskId;
    private AssignmentId assignmentId;

    private Builder() {}

    public B teamId(@Nullable TeamId teamId) {
      this.teamId = teamId;
      return self();
    }

    public B taskId(@Nullable TaskId taskId) {
      this.taskId = taskId;
      return self();
    }

    public B assignmentId(@Nullable AssignmentId assignmentId) {
      this.assignmentId = assignmentId;
      return self();
    }

    @Override
    public @Nonnull TaskAssignmentRequestEntityDto build() {
      return new TaskAssignmentRequestEntityDto(this);
    }
  }
}
