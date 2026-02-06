/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.DomainModelFactory;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.user.User;

public final class InboxFactory extends DomainModelFactory {

  private InboxFactory() {}

  public static @Nonnull Inbox initializeInbox(@Nonnull User user) {
    return new Inbox(InboxId.of(randomId()), user);
  }

  public static @Nonnull Update initializeUpdate(
      @Nonnull UpdateType type,
      @Nonnull String targetId,
      @Nonnull Inbox inbox,
      @Nonnull Instant createdAt) {
    return new Update(UpdateId.of(randomId()), type, targetId, inbox, createdAt);
  }
}
