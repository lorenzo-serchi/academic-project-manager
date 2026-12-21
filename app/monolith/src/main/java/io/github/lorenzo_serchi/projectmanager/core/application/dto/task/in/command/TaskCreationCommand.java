/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class TaskCreationCommand {

  private final SpaceIdExt spaceId;
  private final TaskTitle title;
  private final TaskStatement statement;
  private final boolean drafted;
  private final Set<LabelIdExt> labelIds;
  private final UserIdExt creatorUserId;

  private TaskCreationCommand(@Nonnull Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    title = Objects.requireNonNull(builder.title);
    statement = Objects.requireNonNull(builder.statement);
    drafted = builder.drafted;
    labelIds = Set.copyOf(builder.labelIds);
    creatorUserId = Objects.requireNonNull(builder.creatorUserId);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull TaskTitle title() {
    return title;
  }

  public @Nonnull TaskStatement statement() {
    return statement;
  }

  public boolean drafted() {
    return drafted;
  }

  public @Nonnull Set<LabelIdExt> labelIds() {
    return labelIds;
  }

  public @Nonnull UserIdExt creatorUserId() {
    return creatorUserId;
  }

  public static final class Builder {

    private SpaceIdExt spaceId;
    private TaskTitle title;
    private TaskStatement statement;
    private boolean drafted;
    private Set<LabelIdExt> labelIds = new HashSet<>();
    private UserIdExt creatorUserId;

    private Builder() {}

    public Builder spaceId(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder title(@Nonnull TaskTitle title) {
      this.title = title;
      return this;
    }

    public Builder statement(@Nonnull TaskStatement statement) {
      this.statement = statement;
      return this;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder labelIds(@Nonnull Set<LabelIdExt> labelIds) {
      this.labelIds = labelIds;
      return this;
    }

    public Builder creatorUserId(@Nonnull UserIdExt creatorUserId) {
      this.creatorUserId = creatorUserId;
      return this;
    }

    public @Nonnull TaskCreationCommand build() {
      return new TaskCreationCommand(this);
    }
  }
}
