/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class UpdateCreationCommand {
  private final UpdateType updateType;
  private final String payload;
  private final Set<UserIdExt> targetUserIds;
  private final Instant createdAt;

  private UpdateCreationCommand(@Nonnull Builder builder) {
    updateType = Objects.requireNonNull(builder.updateType);
    payload = Objects.requireNonNull(builder.payload);
    targetUserIds = Objects.requireNonNull(builder.targetUserIds);
    createdAt = Objects.requireNonNull(builder.createdAt);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull UpdateType updateType() {
    return updateType;
  }

  public @Nonnull String payload() {
    return payload;
  }

  public @Nonnull Set<UserIdExt> targetUserIds() {
    return targetUserIds;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public static final class Builder {

    private final Set<UserIdExt> targetUserIds = new HashSet<>();
    private UpdateType updateType;
    private String payload;
    private Instant createdAt;

    private Builder() {}

    public Builder updateType(@Nonnull UpdateType updateType) {
      this.updateType = updateType;
      return this;
    }

    public Builder payload(@Nonnull String payload) {
      this.payload = payload;
      return this;
    }

    public Builder targetUserId(@Nonnull UserIdExt targetUserId) {
      this.targetUserIds.add(targetUserId);
      return this;
    }

    public Builder targetUserIds(@Nonnull Set<UserIdExt> targetUserIds) {
      this.targetUserIds.addAll(targetUserIds);
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public UpdateCreationCommand build() {
      return new UpdateCreationCommand(this);
    }
  }
}
