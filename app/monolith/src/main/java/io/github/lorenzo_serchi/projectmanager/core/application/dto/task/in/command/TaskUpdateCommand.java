/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;

public class TaskUpdateCommand {

  private final TaskIdExt taskId;
  private final NonNullableUpdate<TaskTitle> title;
  private final NonNullableUpdate<TaskStatement> statement;
  private final NonNullableUpdate<Boolean> drafted;

  private TaskUpdateCommand(Builder builder) {
    taskId = Objects.requireNonNull(builder.taskId);
    title = builder.title;
    statement = builder.statement;
    drafted = builder.drafted;
  }

  public static Builder newBuilder(@Nonnull TaskIdExt taskId) {
    return new Builder(taskId);
  }

  public @Nonnull TaskIdExt taskId() {
    return taskId;
  }

  public @Nullable NonNullableUpdate<TaskTitle> title() {
    return title;
  }

  public @Nullable NonNullableUpdate<TaskStatement> statement() {
    return statement;
  }

  public @Nullable NonNullableUpdate<Boolean> drafted() {
    return drafted;
  }

  public static final class Builder {

    private final TaskIdExt taskId;
    private NonNullableUpdate<TaskTitle> title;
    private NonNullableUpdate<TaskStatement> statement;
    private NonNullableUpdate<Boolean> drafted;

    private Builder(@Nonnull TaskIdExt taskId) {
      this.taskId = taskId;
    }

    public Builder title(@Nonnull TaskTitle title) {
      this.title = NonNullableUpdate.of(title);
      return this;
    }

    public Builder statement(@Nonnull TaskStatement statement) {
      this.statement = NonNullableUpdate.of(statement);
      return this;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = NonNullableUpdate.of(drafted);
      return this;
    }

    public TaskUpdateCommand build() {
      return new TaskUpdateCommand(this);
    }
  }
}
