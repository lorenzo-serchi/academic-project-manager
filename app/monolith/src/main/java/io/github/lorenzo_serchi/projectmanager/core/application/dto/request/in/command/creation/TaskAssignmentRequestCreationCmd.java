/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public final class TaskAssignmentRequestCreationCmd extends RequestCreationCmd {

  private final TaskIdExt taskId;
  private final TeamIdExt teamId;

  private <B extends Builder<B>> TaskAssignmentRequestCreationCmd(@Nonnull Builder<B> builder) {
    super(builder);
    this.taskId = Objects.requireNonNull(builder.taskId);
    this.teamId = Objects.requireNonNull(builder.teamId);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull TaskIdExt taskId() {
    return taskId;
  }

  public @Nonnull TeamIdExt teamId() {
    return teamId;
  }

  public static class Builder<B extends Builder<B>> extends RequestCreationCmd.Builder<B> {

    private TaskIdExt taskId;
    private TeamIdExt teamId;

    public B taskId(@Nonnull TaskIdExt taskId) {
      this.taskId = taskId;
      return self();
    }

    public B teamId(@Nonnull TeamIdExt teamId) {
      this.teamId = teamId;
      return self();
    }

    @Override
    public @Nonnull TaskAssignmentRequestCreationCmd build() {
      return new TaskAssignmentRequestCreationCmd(this);
    }
  }
}
