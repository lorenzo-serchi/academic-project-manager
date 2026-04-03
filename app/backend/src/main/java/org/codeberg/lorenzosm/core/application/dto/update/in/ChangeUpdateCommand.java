/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.common.util.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public class ChangeUpdateCommand {

  private final UpdateId updateId;
  private final UserId userId;
  private final Update<Boolean> seen;

  private ChangeUpdateCommand(Builder builder) {
    updateId = Objects.requireNonNull(builder.updateId);
    userId = Objects.requireNonNull(builder.userId);
    seen = builder.seen;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull UpdateId updateId() {
    return updateId;
  }

  public @Nonnull UserId userId() {
    return userId;
  }

  public @Nullable Update<Boolean> seen() {
    return seen;
  }

  public static final class Builder {

    private UpdateId updateId;
    private UserId userId;
    private Update<Boolean> seen;

    private Builder() {}

    public Builder updateId(@Nonnull UpdateId updateId) {
      this.updateId = updateId;
      return this;
    }

    public Builder userId(@Nonnull UserId userId) {
      this.userId = userId;
      return this;
    }

    public Builder seen(boolean seen) {
      this.seen = Update.of(seen);
      return this;
    }

    public ChangeUpdateCommand build() {
      return new ChangeUpdateCommand(this);
    }
  }
}
