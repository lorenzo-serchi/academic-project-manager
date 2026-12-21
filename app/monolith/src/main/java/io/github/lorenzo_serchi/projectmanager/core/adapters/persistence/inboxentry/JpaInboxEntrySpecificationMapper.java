/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.inboxentry;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.inbox.JpaInboxSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByCreatedAfterOrAt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByCreatedBefore;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByInbox;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.BySeen;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByUpdateIdIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntrySpecification.ByUpdateTypeIn;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update_;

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
