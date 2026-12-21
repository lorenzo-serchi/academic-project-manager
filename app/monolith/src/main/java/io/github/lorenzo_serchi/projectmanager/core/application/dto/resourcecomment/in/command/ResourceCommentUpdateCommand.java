/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;

public final class ResourceCommentUpdateCommand {
  private final ResourceCommentIdExt commentId;
  private final NonNullableUpdate<ResourceCommentText> commentText;

  private ResourceCommentUpdateCommand(@Nonnull Builder builder) {
    commentId = Objects.requireNonNull(builder.commentId);
    commentText = builder.commentText;
  }

  public static @Nonnull Builder newBuilder(@Nonnull ResourceCommentIdExt commentId) {
    return new Builder(commentId);
  }

  public @Nonnull ResourceCommentIdExt commentId() {
    return commentId;
  }

  public @Nullable NonNullableUpdate<ResourceCommentText> commentText() {
    return commentText;
  }

  public static final class Builder {
    private final ResourceCommentIdExt commentId;
    private NonNullableUpdate<ResourceCommentText> commentText;

    private Builder(@Nonnull ResourceCommentIdExt commentId) {
      this.commentId = commentId;
    }

    public Builder commentText(@Nonnull ResourceCommentText commentText) {
      this.commentText = NonNullableUpdate.of(commentText);
      return this;
    }

    public @Nonnull ResourceCommentUpdateCommand build() {
      return new ResourceCommentUpdateCommand(this);
    }
  }
}
