/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceData;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class ResourceCreationCommand {

  private final AssignmentIdExt assignmentId;
  private final ResourceCreationParameters resourceCreationParameters;
  private final UserIdExt creatorId;
  private final Set<LabelIdExt> labelIds;

  private ResourceCreationCommand(@Nonnull Builder builder) {
    assignmentId = Objects.requireNonNull(builder.assignmentId);
    resourceCreationParameters = Objects.requireNonNull(builder.resourceCreationParameters);
    creatorId = Objects.requireNonNull(builder.creatorId);
    labelIds = Set.copyOf(builder.labelIds);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull AssignmentIdExt assignmentId() {
    return assignmentId;
  }

  public @Nonnull ResourceName name() {
    return resourceCreationParameters.name();
  }

  public @Nullable ResourceIdExt parentFolderId() {
    return resourceCreationParameters.parentFolderId();
  }

  public @Nullable ResourceData data() {
    return resourceCreationParameters.data();
  }

  public @Nonnull UserIdExt creatorId() {
    return creatorId;
  }

  public @Nonnull Set<LabelIdExt> labelIds() {
    return labelIds;
  }

  public static final class Builder {

    private AssignmentIdExt assignmentId;
    private ResourceCreationParameters resourceCreationParameters;
    private UserIdExt creatorId;
    private Set<LabelIdExt> labelIds = new HashSet<>();

    private Builder() {}

    public Builder assignmentId(@Nonnull AssignmentIdExt assignmentId) {
      this.assignmentId = assignmentId;
      return this;
    }

    public Builder resourceParameters(@Nonnull ResourceCreationParameters parameters) {
      this.resourceCreationParameters = parameters;
      return this;
    }

    public Builder creatorId(@Nonnull UserIdExt creatorId) {
      this.creatorId = creatorId;
      return this;
    }

    public Builder labelIds(@Nonnull Set<LabelIdExt> labelIds) {
      this.labelIds = labelIds;
      return this;
    }

    public @Nonnull ResourceCreationCommand build() {
      return new ResourceCreationCommand(this);
    }
  }
}
