/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public interface InboxRepository extends BaseRepository<Inbox> {

  Optional<Inbox> findOfUser(
      @Nonnull UserId userId, @Nonnull EntityLoadStrategy<Inbox> loadStrategy);

  @Nonnull
  Set<Inbox> findForUsersListeningForUpdateType(
      @Nonnull Set<UserId> userIds,
      @Nonnull UpdateType updateType,
      @Nonnull EntityLoadStrategy<Inbox> loadStrategy);
}
