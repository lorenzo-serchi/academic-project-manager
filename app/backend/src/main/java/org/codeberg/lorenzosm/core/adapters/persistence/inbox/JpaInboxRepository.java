/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.inbox;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.TransactionScoped;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.inbox.Inbox;
import org.codeberg.lorenzosm.core.domain.model.inbox.InboxRepository;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@TransactionScoped
public class JpaInboxRepository extends JpaBaseRepository<Inbox, BaseCursor<Inbox>>
    implements InboxRepository {

  @Inject
  public JpaInboxRepository(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig config) {
    super(em, config);
  }

  @Override
  public Optional<Inbox> findOfUser(
      @Nonnull UserId userId, @Nonnull EntityLoadStrategy<Inbox> loadStrategy) {
    final TypedQuery<Inbox> q =
        em.createQuery("""
                SELECT i
                FROM Inbox i
                WHERE i.userId = :userId
                """, Inbox.class)
            .setParameter("userId", userId);
    Inbox inbox = null;
    try {
      inbox = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(inbox);
  }

  @Override
  public @Nonnull Set<Inbox> findForUsersListeningForUpdateType(
      @Nonnull Set<UserId> userIds,
      @Nonnull UpdateType updateType,
      @Nonnull EntityLoadStrategy<Inbox> loadStrategy) {
    if (userIds.isEmpty()) {
      return emptySet();
    }
    final TypedQuery<Inbox> q =
        em.createQuery("""
                SELECT i
                FROM Inbox i
                WHERE i.user.userId IN :userIds
                  AND KEY(i.updatePreferences) = :updateType
                  AND VALUE(i.updatePreferences) = TRUE
                """, Inbox.class)
            .setParameter("userIds", userIds)
            .setParameter("updateType", updateType);
    return super.applyLoadStrategy(q, loadStrategy).getResultStream().collect(Collectors.toSet());
  }
}
