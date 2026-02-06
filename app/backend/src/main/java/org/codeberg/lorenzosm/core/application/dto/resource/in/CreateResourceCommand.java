/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class CreateResourceCommand {
  private final AssignmentId assignmentId;
  private final ResourceId parentFolderId;
  private final ResourceName name;
  private final ResourceData data;
  private final UserId creatorId;

  private CreateResourceCommand(@Nonnull Builder builder) {
    assignmentId = Objects.requireNonNull(builder.assignmentId);
    name = Objects.requireNonNull(builder.name);
    parentFolderId = builder.parentFolderId;
    data = builder.data;
    creatorId = Objects.requireNonNull(builder.creatorId);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull AssignmentId assignmentId() {
    return assignmentId;
  }

  public @Nonnull ResourceName name() {
    return name;
  }

  public @Nullable ResourceId parentFolderId() {
    return parentFolderId;
  }

  public @Nullable ResourceData data() {
    return data;
  }

  public @Nonnull UserId creatorId() {
    return creatorId;
  }

  public static final class Builder {
    private AssignmentId assignmentId;
    private ResourceName name;
    private ResourceId parentFolderId;
    private ResourceData data;
    private UserId creatorId;

    private Builder() {}

    public Builder assignmentId(@Nonnull AssignmentId assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public Builder name(@Nonnull ResourceName name) {
      this.name = name;
      return this;
    }

    public Builder parentFolderId(@Nullable ResourceId parentFolderId) {
      this.parentFolderId = parentFolderId;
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
