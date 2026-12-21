/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

public final class InboxFactory extends DomainModelFactory {

  private InboxFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull Inbox.Builder newInboxBuilder(@Nonnull User user) {
    return Inbox.newBuilder(user);
  }

  public static @Nonnull Update initializeUpdate(
      @Nonnull UpdateType type, @Nonnull String payload, @Nonnull Instant now) {
    return Update.of(UpdateIdExt.of(randomId()), type, payload, now);
  }
}
