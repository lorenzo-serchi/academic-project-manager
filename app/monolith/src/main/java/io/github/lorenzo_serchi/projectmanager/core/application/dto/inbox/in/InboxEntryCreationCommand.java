/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public final class InboxEntryCreationCommand {
  private final UpdateIdExt updateId;
  private final Set<UserIdExt> targetUserIds;

  private InboxEntryCreationCommand(@Nonnull Builder builder) {
    updateId = Objects.requireNonNull(builder.updateId);
    targetUserIds = Objects.requireNonNull(builder.targetUserIds);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull UpdateIdExt updateId() {
    return updateId;
  }

  public @Nonnull Set<UserIdExt> targetUserIds() {
    return targetUserIds;
  }

  public static final class Builder {

    private UpdateIdExt updateId;
    private Set<UserIdExt> targetUserIds;

    private Builder() {}

    public Builder updateId(@Nonnull UpdateIdExt updateId) {
      this.updateId = updateId;
      return this;
    }

    public Builder targetUserIds(@Nonnull Set<UserIdExt> targetUserIds) {
      this.targetUserIds = targetUserIds;
      return this;
    }

    public InboxEntryCreationCommand build() {
      return new InboxEntryCreationCommand(this);
    }
  }
}
