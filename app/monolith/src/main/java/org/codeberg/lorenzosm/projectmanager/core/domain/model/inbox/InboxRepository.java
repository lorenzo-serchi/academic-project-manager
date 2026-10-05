/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.Repository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Inbox.InboxLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public interface InboxRepository extends Repository<Inbox, UserIdExt, InboxLoadableField> {

  void addSubscriptions(@Nonnull Set<InboxSubscription> inboxSubscriptions);

  void removeSubscriptions(@Nonnull Inbox inbox, @Nonnull Set<UpdateType> subscriptionTypes);
}
