/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.inboxentry;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.inbox.JpaInboxSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntrySpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByInbox;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntrySpecification.BySeen;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByUpdateIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByUpdateTypeIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxEntry_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Inbox_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Update_;

@ApplicationScoped
public class JpaInboxEntrySpecificationMapper
    extends JpaBaseSpecificationMapper<InboxEntry, InboxEntryId> {

  private final JpaInboxSpecificationMapper jpaInboxSpecificationMapper;

  @Inject
  public JpaInboxEntrySpecificationMapper(
      @Nonnull JpaInboxSpecificationMapper jpaInboxSpecificationMapper) {
    super(InboxEntry.class);
    this.jpaInboxSpecificationMapper = jpaInboxSpecificationMapper;
  }

  @Override
  protected final @Nonnull JpaSpecification<InboxEntry> toJpaSpecification(
      @Nonnull LeafSpecification<InboxEntry> spec) {
    if (spec instanceof InboxEntrySpecification inboxEntrySpecification) {
      return switch (inboxEntrySpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByUpdateIdIn byUpdateIdIn -> toJpa(byUpdateIdIn);
        case BySeen bySeen -> toJpa(bySeen);
        case ByUpdateTypeIn byUpdateTypeIn -> toJpa(byUpdateTypeIn);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByInbox byInbox -> toJpa(byInbox);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<InboxEntry> toJpa(@Nonnull ByIdIn s) {
    return (inboxEntry, cb, ctx) -> inboxEntry.get(InboxEntry_.inboxEntryId).in(s.ids());
  }

  private @Nonnull JpaSpecification<InboxEntry> toJpa(@Nonnull ByUpdateIdIn s) {
    return (inboxEntry, cb, ctx) -> {
      final Join<InboxEntry, Update> inboxEntryUpdate = ctx.join(inboxEntry, InboxEntry_.update);
      return cb.equal(inboxEntryUpdate.get(Update_.updateId), s.updateId());
    };
  }

  private @Nonnull JpaSpecification<InboxEntry> toJpa(@Nonnull BySeen s) {
    return (inboxEntry, cb, ctx) ->
        s.value()
            ? inboxEntry.get(InboxEntry_.seenAt).isNotNull()
            : inboxEntry.get(InboxEntry_.seenAt).isNull();
  }

  private @Nonnull JpaSpecification<InboxEntry> toJpa(@Nonnull ByUpdateTypeIn s) {
    return (inboxEntry, cb, ctx) -> {
      final Join<InboxEntry, Update> inboxEntryUpdate = ctx.join(inboxEntry, InboxEntry_.update);
      return inboxEntryUpdate.get(Update_.type).in(s.types());
    };
  }

  private @Nonnull JpaSpecification<InboxEntry> toJpa(@Nonnull ByCreatedBefore s) {
    return (inboxEntry, cb, ctx) -> {
      final Join<InboxEntry, Update> inboxEntryUpdate = ctx.join(inboxEntry, InboxEntry_.update);
      return cb.lessThan(inboxEntryUpdate.get(Update_.createdAt), s.instant());
    };
  }

  private @Nonnull JpaSpecification<InboxEntry> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (inboxEntry, cb, ctx) -> {
      final Join<InboxEntry, Update> inboxEntryUpdate = ctx.join(inboxEntry, InboxEntry_.update);
      return cb.greaterThanOrEqualTo(inboxEntryUpdate.get(Update_.createdAt), s.instant());
    };
  }

  private @Nonnull JpaSpecification<InboxEntry> toJpa(@Nonnull ByInbox s) {
    return (inboxEntry, cb, ctx) ->
        inboxEntry
            .get(InboxEntry_.inbox)
            .get(Inbox_.id)
            .in(jpaInboxSpecificationMapper.getInboxDbIdsMatching(s.inboxSpecification(), ctx, cb));
  }
}
