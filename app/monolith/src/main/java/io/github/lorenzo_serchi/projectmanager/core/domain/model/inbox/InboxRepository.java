/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox.InboxLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public interface InboxRepository extends Repository<Inbox, UserIdExt, InboxLoadableField> {

  void addSubscriptions(@Nonnull Set<InboxSubscription> inboxSubscriptions);

  void removeSubscriptions(@Nonnull Inbox inbox, @Nonnull Set<UpdateType> subscriptionTypes);
}
