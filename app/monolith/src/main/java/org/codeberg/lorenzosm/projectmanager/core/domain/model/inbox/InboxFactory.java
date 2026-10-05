/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;

public final class InboxFactory extends DomainModelFactory {

  private InboxFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull Inbox.Builder newInboxBuilder(@Nonnull User user) {
    return Inbox.newBuilder(user);
  }

  public static @Nonnull Update initializeUpdate(
      @Nonnull UpdateType type, @Nonnull String payload, @Nonnull Instant now) {
    return new Update(UpdateIdExt.of(randomId()), type, payload, now);
  }
}
