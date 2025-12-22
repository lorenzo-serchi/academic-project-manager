/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourcePath;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class CreateResourceCommand {
  private final TaskId taskId;
  private final ResourceName name;
  private final ResourcePath path;
  private final ResourceData data;
  private final UserId creatorId;

  private CreateResourceCommand(@Nonnull Builder builder) {
    taskId = Objects.requireNonNull(builder.taskId);
    name = Objects.requireNonNull(builder.name);
    path = Objects.requireNonNull(builder.path);
    data = builder.data;
    creatorId = Objects.requireNonNull(builder.creatorId);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull TaskId taskId() {
    return taskId;
  }

  public @Nonnull ResourceName name() {
    return name;
  }

  public @Nonnull ResourcePath path() {
    return path;
  }

  public @Nullable ResourceData data() {
    return data;
  }

  public @Nonnull UserId creatorId() {
    return creatorId;
  }

  public static final class Builder {

    private TaskId taskId;
    private ResourceName name;
    private ResourcePath path;
    private ResourceData data;
    private UserId creatorId;

    private Builder() {}

    public Builder taskId(@Nonnull TaskId taskId) {
      this.taskId = taskId;
      return this;
    }

    public Builder name(@Nonnull ResourceName name) {
      this.name = name;
      return this;
    }

    public Builder path(@Nonnull ResourcePath path) {
      this.path = path;
      return this;
    }

    public Builder data(@Nullable ResourceData data) {
      this.data = data;
      return this;
    }

    public Builder creatorId(@Nonnull UserId creatorId) {
      this.creatorId = creatorId;
      return this;
    }

    public CreateResourceCommand build() {
      return new CreateResourceCommand(this);
    }
  }
}
