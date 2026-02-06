/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public final class CreateTaskAssignmentRequestCmd extends CreateRequestCmd {

  private final TaskId taskId;
  private final TeamId teamId;

  private <B extends Builder<B>> CreateTaskAssignmentRequestCmd(@Nonnull Builder<B> builder) {
    super(builder);
    this.taskId = Objects.requireNonNull(builder.taskId);
    this.teamId = Objects.requireNonNull(builder.teamId);
  }

  public static <B extends Builder<B>> @Nonnull Builder<B> newBuilder() {
    return new Builder<>();
  }

  public @Nonnull TaskId taskId() {
    return taskId;
  }

  public @Nonnull TeamId teamId() {
    return teamId;
  }

  public static class Builder<B extends Builder<B>> extends CreateRequestCmd.Builder<B> {

    private TaskId taskId;
    private TeamId teamId;

    public B taskId(@Nonnull TaskId taskId) {
      this.taskId = taskId;
      return self();
    }

    public B teamId(@Nonnull TeamId teamId) {
      this.teamId = teamId;
      return self();
    }

    @Override
    public @Nonnull CreateTaskAssignmentRequestCmd build() {
      return new CreateTaskAssignmentRequestCmd(this);
    }
  }
}
