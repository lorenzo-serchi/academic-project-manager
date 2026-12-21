/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class ResourceCommentFetchOptions {
  private final Set<ResourceCommentFetchOptionalField> fieldsToInclude;
  private final UserIdExt requesterUserId;

  private ResourceCommentFetchOptions(@Nonnull Builder builder) {
    fieldsToInclude = Set.copyOf(builder.fieldsToInclude);
    requesterUserId = builder.requesterUserId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull ResourceCommentFetchOptions ofDefault() {
    return newBuilder().build();
  }

  public @Nonnull Set<ResourceCommentFetchOptionalField> fieldsToInclude() {
    return fieldsToInclude;
  }

  public @Nullable UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public static final class Builder {
    private Set<ResourceCommentFetchOptionalField> fieldsToInclude = new HashSet<>();
    private UserIdExt requesterUserId;

    private Builder() {}

    public Builder fieldsToInclude(
        @Nonnull Set<ResourceCommentFetchOptionalField> fieldsToInclude) {
      this.fieldsToInclude = fieldsToInclude;
      return this;
    }

    public Builder requesterUserId(@Nullable UserIdExt requesterUserId) {
      this.requesterUserId = requesterUserId;
      return this;
    }

    public @Nonnull ResourceCommentFetchOptions build() {
      return new ResourceCommentFetchOptions(this);
    }
  }
}
