/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface InboxEntrySpecification extends LeafSpecification<InboxEntry> {

  static @Nonnull ByIdIn inboxEntryIdIs(@Nonnull InboxEntryId inboxEntryId) {
    return new ByIdIn(Set.of(inboxEntryId));
  }

  static @Nonnull ByUpdateIdIn updateOfTheInboxEntryHasId(@Nonnull UpdateIdExt updateId) {
    return new ByUpdateIdIn(Set.of(updateId));
  }

  static @Nonnull BySeen inboxEntrySeenStatusIs(boolean value) {
    return new BySeen(value);
  }

  static @Nonnull ByUpdateTypeIn updateOfTheInboxEntryHasTypeIn(@Nonnull Set<UpdateType> types) {
    return new ByUpdateTypeIn(types);
  }

  static @Nonnull ByCreatedAfterOrAt updateOfTheInboxEntryIsCreatedAfterOrAt(
      @Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore updateOfTheInboxEntryIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByInbox inboxEntryUserIdIs(@Nonnull UserIdExt userId) {
    return new ByInbox(InboxSpecification.inboxUserIdIs(userId));
  }

  record ByIdIn(@Nonnull Set<InboxEntryId> ids) implements InboxEntrySpecification {}

  record ByUpdateIdIn(@Nonnull Set<UpdateIdExt> updateId) implements InboxEntrySpecification {}

  record BySeen(boolean value) implements InboxEntrySpecification {}

  record ByUpdateTypeIn(@Nonnull Set<UpdateType> types) implements InboxEntrySpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements InboxEntrySpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements InboxEntrySpecification {}

  record ByInbox(@Nonnull Specification<Inbox> inboxSpecification)
      implements InboxEntrySpecification {}
}
