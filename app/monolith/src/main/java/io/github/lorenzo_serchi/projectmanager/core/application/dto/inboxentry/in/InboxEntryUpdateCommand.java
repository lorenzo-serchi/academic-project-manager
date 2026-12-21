/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.UpdateIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class InboxEntryUpdateCommand {

  private final UpdateIdExt updateId;
  private final UserIdExt userId;
  private final NonNullableUpdate<Boolean> seen;

  private InboxEntryUpdateCommand(@Nonnull Builder builder) {
    updateId = Objects.requireNonNull(builder.updateId);
    userId = Objects.requireNonNull(builder.userId);
    seen = builder.seen;
  }

  public static @Nonnull Builder newBuilder(@Nonnull UpdateIdExt updateId) {
    return new Builder(updateId);
  }

  public @Nonnull UpdateIdExt updateId() {
    return updateId;
  }

  public @Nonnull UserIdExt userId() {
    return userId;
  }

  public @Nullable NonNullableUpdate<Boolean> seen() {
    return seen;
  }

  public static final class Builder {

    private final UpdateIdExt updateId;
    private UserIdExt userId;
    private NonNullableUpdate<Boolean> seen;

    private Builder(@Nonnull UpdateIdExt updateId) {
      this.updateId = updateId;
    }

    public Builder userId(@Nonnull UserIdExt userId) {
      this.userId = userId;
      return this;
    }

    public Builder seen(boolean seen) {
      this.seen = NonNullableUpdate.of(seen);
      return this;
    }

    public InboxEntryUpdateCommand build() {
      return new InboxEntryUpdateCommand(this);
    }
  }
}
