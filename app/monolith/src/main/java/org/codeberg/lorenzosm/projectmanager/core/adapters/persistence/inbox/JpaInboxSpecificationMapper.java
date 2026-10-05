/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.inbox;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Subquery;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaContext;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Inbox;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxSpecification.BySubscribedToAll;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxSpecification.ByUserDbIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxSpecification.ByUserIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxSubscription;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxSubscription_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.InboxSubscription_.InboxSubscriptionId_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Inbox_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User_;

@ApplicationScoped
public class JpaInboxSpecificationMapper extends JpaBaseSpecificationMapper<Inbox, Long> {

  public JpaInboxSpecificationMapper() {
    super(Inbox.class);
  }

  @Override
  protected final @Nonnull JpaSpecification<Inbox> toJpaSpecification(
      @Nonnull LeafSpecification<Inbox> spec) {
    if (spec instanceof InboxSpecification inboxSpecification) {
      return switch (inboxSpecification) {
        case ByUserIdIn byUserIdIn -> toJpa(byUserIdIn);
        case BySubscribedToAll bySubscribedToAll -> toJpa(bySubscribedToAll);
        case ByUserDbIdIn byUserDbIdIn -> toJpa(byUserDbIdIn);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  public @Nonnull Subquery<Long> getInboxDbIdsMatching(
      @Nonnull Specification<Inbox> inboxSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        inboxSpecification, inbox -> inbox.get(AbstractBaseEntity_.id), Long.class, ctx, cb);
  }

  private @Nonnull JpaSpecification<Inbox> toJpa(@Nonnull ByUserIdIn s) {
    return (inbox, cb, ctx) -> ctx.join(inbox, Inbox_.user).get(User_.userId).in(s.userIds());
  }

  private @Nonnull JpaSpecification<Inbox> toJpa(@Nonnull BySubscribedToAll s) {
    return (inbox, cb, ctx) -> {
      final Join<Inbox, InboxSubscription> subscriptions = ctx.join(inbox, Inbox_.subscriptions);
      return subscriptions
          .get(InboxSubscription_.subscriptionId)
          .get(InboxSubscriptionId_.type)
          .in(s.updateTypes());
    };
  }

  private @Nonnull JpaSpecification<Inbox> toJpa(@Nonnull ByUserDbIdIn s) {
    return (inbox, cb, ctx) -> inbox.get(Inbox_.user).get(AbstractBaseEntity_.id).in(s.userDbIds());
  }
}
