/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class CreateUpdateCommand {
  private final UpdateType updateType;
  private final String payload;
  private final Set<UserId> targetUserIds;
  private final Instant createdAt;

  private CreateUpdateCommand(@Nonnull Builder builder) {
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

  public @Nonnull Set<UserId> targetUserIds() {
    return targetUserIds;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public static final class Builder {

    private UpdateType updateType;
    private String payload;
    private final Set<UserId> targetUserIds = new HashSet<>();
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

    public Builder targetUserId(@Nonnull UserId targetUserId) {
      this.targetUserIds.add(targetUserId);
      return this;
    }

    public Builder targetUserIds(@Nonnull Set<UserId> targetUserIds) {
      this.targetUserIds.addAll(targetUserIds);
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public CreateUpdateCommand build() {
      return new CreateUpdateCommand(this);
    }
  }
}
