/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.inbox;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox.InboxLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxSubscription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Inbox_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User_;

@TransactionScoped
public class JpaInboxRepository extends JpaAbstractRepository<Inbox, UserIdExt, InboxLoadableField>
    implements InboxRepository {

  @Inject
  public JpaInboxRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaInboxSpecificationMapper specificationMapper) {
    super(
        Inbox.class,
        InboxSpecification::inboxUserIdIs,
        null,
        specificationMapper,
        jpaUtils,
        config,
        em);
  }

  @Override
  public void addSubscriptions(@Nonnull Set<InboxSubscription> inboxSubscriptions) {
    jpaUtils.addAll(inboxSubscriptions, config.jdbcBatchSize());
  }

  @Override
  public void removeSubscriptions(
      @Nonnull Inbox inbox, @Nonnull Set<UpdateType> subscriptionTypes) {
    em.createQuery("DELETE FROM InboxSubscription p WHERE p.inbox = :inbox")
        .setParameter("inbox", inbox)
        .executeUpdate();
  }

  @Override
  protected @Nonnull EntityGraph<Inbox> toEntityGraph(
      @Nonnull Set<InboxLoadableField> fieldsToLoad) {
    final EntityGraph<Inbox> graph = em.createEntityGraph(Inbox.class);
    for (InboxLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case USER -> graph.addAttributeNode(Inbox_.user);
            case USER_ROLES -> graph.addSubgraph(Inbox_.user).addAttributeNode(User_.roles);
            case SUBSCRIPTIONS -> graph.addAttributeNode(Inbox_.subscriptions);
          };
    }
    return graph;
  }
}
