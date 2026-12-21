/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface InboxSpecification extends LeafSpecification<Inbox> {

  static @Nonnull ByUserDbIdIn inboxUserIs(@Nonnull User user) {
    return new ByUserDbIdIn(Set.of(user.getIdNonNull()));
  }

  static @Nonnull ByUserIdIn inboxUserIdIs(@Nonnull UserIdExt userId) {
    return new ByUserIdIn(Set.of(userId));
  }

  static @Nonnull ByUserIdIn inboxUserIdIsIn(@Nonnull Set<UserIdExt> userIds) {
    return new ByUserIdIn(Set.copyOf(userIds));
  }

  static @Nonnull BySubscribedToAll inboxIsSubscribedTo(@Nonnull UpdateType type) {
    return new BySubscribedToAll(Set.of(type));
  }

  static @Nonnull BySubscribedToAll inboxIsSubscribedToAll(@Nonnull Set<UpdateType> types) {
    return new BySubscribedToAll(Set.copyOf(types));
  }

  record ByUserIdIn(@Nonnull Set<UserIdExt> userIds) implements InboxSpecification {}

  record ByUserDbIdIn(@Nonnull Set<Long> userDbIds) implements InboxSpecification {}

  record BySubscribedToAll(@Nonnull Set<UpdateType> updateTypes) implements InboxSpecification {}
}
