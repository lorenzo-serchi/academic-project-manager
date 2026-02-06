/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.in;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class AssignTaskCommand {

  private final TaskId taskId;
  private final TeamId teamId;
  private final Set<UserId> advisorUserIds;

  private AssignTaskCommand(Builder builder) {
    taskId = Objects.requireNonNull(builder.taskId);
    teamId = Objects.requireNonNull(builder.teamId);
    advisorUserIds = Objects.requireNonNull(builder.advisorUserIds);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull TaskId taskId() {
    return taskId;
  }

  public @Nonnull TeamId teamId() {
    return teamId;
  }

  public @Nonnull Set<UserId> advisorUserIds() {
    return advisorUserIds;
  }

  public static final class Builder {

    private TaskId taskId;
    private TeamId teamId;
    private Set<UserId> advisorUserIds = new HashSet<>();

    private Builder() {}

    public Builder taskId(@Nonnull TaskId taskId) {
      this.taskId = taskId;
      return this;
    }

    public Builder teamId(@Nonnull TeamId teamId) {
      this.teamId = teamId;
      return this;
    }

    public Builder advisorUserIds(@Nonnull Set<UserId> advisorUserIds) {
      this.advisorUserIds = advisorUserIds;
      return this;
    }

    public AssignTaskCommand build() {
      return new AssignTaskCommand(this);
    }
  }
}
