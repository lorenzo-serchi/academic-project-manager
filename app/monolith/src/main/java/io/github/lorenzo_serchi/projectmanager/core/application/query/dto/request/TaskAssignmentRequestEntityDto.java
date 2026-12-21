/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public final class TaskAssignmentRequestEntityDto extends RequestEntityDto {

  private final TeamIdExt teamId;
  private final TaskIdExt taskId;
  private final TaskTitle taskTitle;
  private final AssignmentIdExt assignmentId;

  private <B extends Builder<B>> TaskAssignmentRequestEntityDto(@Nonnull Builder<B> builder) {
    super(builder);
    teamId = Objects.requireNonNull(builder.teamId);
    taskId = Objects.requireNonNull(builder.taskId);
    taskTitle = Objects.requireNonNull(builder.taskTitle);
    assignmentId = builder.assignmentId;
  }

  public static <B extends Builder<B>> Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull TeamIdExt teamId() {
    return teamId;
  }

  public @Nonnull TaskIdExt taskId() {
    return taskId;
  }

  public @Nonnull TaskTitle taskTitle() {
    return taskTitle;
  }

  public @Nullable AssignmentIdExt assignmentId() {
    return assignmentId;
  }

  public static class Builder<B extends Builder<B>> extends RequestEntityDto.Builder<B> {

    private TeamIdExt teamId;
    private TaskIdExt taskId;
    private TaskTitle taskTitle;
    private AssignmentIdExt assignmentId;

    private Builder() {}

    public B teamId(@Nonnull TeamIdExt teamId) {
      this.teamId = teamId;
      return self();
    }

    public B taskId(@Nonnull TaskIdExt taskId) {
      this.taskId = taskId;
      return self();
    }

    public B taskTitle(@Nonnull TaskTitle taskTitle) {
      this.taskTitle = taskTitle;
      return self();
    }

    public B assignmentId(@Nullable AssignmentIdExt assignmentId) {
      this.assignmentId = assignmentId;
      return self();
    }

    @Override
    public @Nonnull TaskAssignmentRequestEntityDto build() {
      return new TaskAssignmentRequestEntityDto(this);
    }
  }
}
