/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.task.in;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskStatement;
import org.codeberg.lorenzosm.core.domain.model.task.TaskTitle;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class CreateTaskCommand {

  private final SpaceId spaceId;
  private final TaskTitle title;
  private final TaskStatement statement;
  private final boolean drafted;
  private final Set<LabelId> labelIds;
  private final UserId creatorUserId;

  private CreateTaskCommand(Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    title = Objects.requireNonNull(builder.title);
    statement = Objects.requireNonNull(builder.statement);
    drafted = builder.drafted;
    labelIds = Set.copyOf(builder.labelIds);
    creatorUserId = Objects.requireNonNull(builder.creatorUserId);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceId spaceId() {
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

  public @Nonnull Set<LabelId> labelIds() {
    return labelIds;
  }

  public @Nonnull UserId creatorUserId() {
    return creatorUserId;
  }

  public static final class Builder {

    private SpaceId spaceId;
    private TaskTitle title;
    private TaskStatement statement;
    private boolean drafted;
    private Set<LabelId> labelIds = new HashSet<>();
    private UserId creatorUserId;

    private Builder() {}

    public Builder spaceId(@Nonnull SpaceId spaceId) {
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

    public Builder labelIds(@Nonnull Set<LabelId> labelIds) {
      this.labelIds = labelIds;
      return this;
    }

    public Builder creatorUserId(@Nonnull UserId creatorUserId) {
      this.creatorUserId = creatorUserId;
      return this;
    }

    public CreateTaskCommand build() {
      return new CreateTaskCommand(this);
    }
  }
}
