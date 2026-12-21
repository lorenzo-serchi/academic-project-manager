/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class InboxUpdateCommand {
  private final UserIdExt userId;
  private final NonNullableUpdate<Set<UpdateType>> subscriptionsToAdd;
  private final NonNullableUpdate<Set<UpdateType>> subscriptionsToRemove;

  private InboxUpdateCommand(@Nonnull Builder builder) {
    userId = Objects.requireNonNull(builder.userId);
    subscriptionsToAdd = builder.subscriptionsToAdd;
    subscriptionsToRemove = builder.subscriptionsToRemove;
  }

  public static Builder newBuilder(@Nonnull UserIdExt userId) {
    return new Builder(userId);
  }

  public @Nonnull UserIdExt userId() {
    return userId;
  }

  public @Nullable NonNullableUpdate<Set<UpdateType>> subscriptionsToAdd() {
    return subscriptionsToAdd;
  }

  public @Nullable NonNullableUpdate<Set<UpdateType>> subscriptionsToRemove() {
    return subscriptionsToRemove;
  }

  public static final class Builder {

    private final UserIdExt userId;
    private NonNullableUpdate<Set<UpdateType>> subscriptionsToAdd;
    private NonNullableUpdate<Set<UpdateType>> subscriptionsToRemove;

    private Builder(@Nonnull UserIdExt userId) {
      this.userId = userId;
    }

    public Builder addSubscription(@Nonnull UpdateType type) {
      if (subscriptionsToAdd == null) {
        subscriptionsToAdd = NonNullableUpdate.of(new HashSet<>(Set.of(type)));
      } else {
        subscriptionsToAdd.get().add(type);
      }
      return this;
    }

    public Builder removeSubscription(@Nonnull UpdateType type) {
      if (subscriptionsToRemove == null) {
        subscriptionsToRemove = NonNullableUpdate.of(new HashSet<>(Set.of(type)));
      } else {
        subscriptionsToRemove.get().add(type);
      }
      return this;
    }

    public @Nonnull InboxUpdateCommand build() {
      return new InboxUpdateCommand(this);
    }
  }
}
