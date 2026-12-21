/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class ResourceCommentCreationCommand {

  private final ResourceIdExt resourceId;
  private final ResourceCommentText text;
  private final UserIdExt creatorUserId;

  private ResourceCommentCreationCommand(Builder builder) {
    resourceId = Objects.requireNonNull(builder.resourceId);
    text = Objects.requireNonNull(builder.text);
    creatorUserId = Objects.requireNonNull(builder.creatorUserId);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull ResourceIdExt resourceId() {
    return resourceId;
  }

  public @Nonnull ResourceCommentText text() {
    return text;
  }

  public @Nonnull UserIdExt creatorUserId() {
    return creatorUserId;
  }

  public static final class Builder {

    private ResourceIdExt resourceId;
    private ResourceCommentText text;
    private UserIdExt creatorUserId;

    private Builder() {}

    public Builder resourceId(@Nonnull ResourceIdExt resourceId) {
      this.resourceId = resourceId;
      return this;
    }

    public Builder text(@Nonnull ResourceCommentText text) {
      this.text = text;
      return this;
    }

    public Builder creatorUserId(@Nonnull UserIdExt creatorUserId) {
      this.creatorUserId = creatorUserId;
      return this;
    }

    public ResourceCommentCreationCommand build() {
      return new ResourceCommentCreationCommand(this);
    }
  }
}
