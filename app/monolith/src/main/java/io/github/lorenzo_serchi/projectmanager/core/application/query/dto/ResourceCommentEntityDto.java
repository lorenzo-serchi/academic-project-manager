/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;

public record ResourceCommentEntityDto(
    // non-optional fields
    long id,
    @Nonnull ResourceCommentIdExt commentId,
    @Nonnull ResourceCommentText text,
    @Nonnull Instant createdAt,
    @Nonnull Instant modifiedAt,
    @Nonnull SpaceMemberEntityDto creator)
    implements EntityDto {

  private ResourceCommentEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.commentId,
        builder.text,
        builder.createdAt,
        builder.modifiedAt,
        builder.creator);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private ResourceCommentIdExt commentId;
    private ResourceCommentText text;
    private Instant createdAt;
    private Instant modifiedAt;
    private SpaceMemberEntityDto creator;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder commentId(@Nonnull ResourceCommentIdExt commentId) {
      this.commentId = commentId;
      return this;
    }

    public Builder text(@Nonnull ResourceCommentText text) {
      this.text = text;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder modifiedAt(@Nonnull Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public Builder creator(@Nonnull SpaceMemberEntityDto creator) {
      this.creator = creator;
      return this;
    }

    public ResourceCommentEntityDto build() {
      return new ResourceCommentEntityDto(this);
    }
  }
}
