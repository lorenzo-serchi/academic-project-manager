/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.inbox;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.util.Optional;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateCursor;
import org.codeberg.lorenzosm.core.application.services.inbox.internal.UpdateEntityDto;
import org.codeberg.lorenzosm.core.application.services.inbox.internal.UpdateQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateId;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateRepository;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update_;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@TransactionScoped
public class JpaUpdateRepository extends JpaBaseRepository<Update, UpdateCursor>
    implements UpdateRepository, UpdateQueryRepository {

  public JpaUpdateRepository(
      @Nullable JpaUpdateSpecificationMapper updateSpecificationMapper,
      @Nullable JpaUpdateSortRuleMapper updateSortRuleMapper,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config) {
    super(updateSpecificationMapper, updateSortRuleMapper, Update.class, em, config);
  }

  @Override
  public Optional<Update> findByIdForUser(
      @Nonnull UpdateId updateId, @Nonnull UserId userId, @Nonnull EntityLoadStrategy<Update> loadStrategy) {
    final TypedQuery<Update> q =
        em.createQuery("""
                    SELECT u
                    FROM Update u
                    WHERE u.updateId = :updateId
                      AND u.userId = :userId
                    """, Update.class)
            .setParameter("updateId", updateId)
            .setParameter("userId", userId);
    Update update = null;
    try {
      update = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(update);
  }

  @Override
  public @Nonnull CursoredPage<UpdateEntityDto> findAll(
      @Nonnull Query<Update, UpdateCursor> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<UpdateEntityDto> cq = cb.createQuery(UpdateEntityDto.class);
    final Root<Update> update = cq.from(Update.class);
    cq.select(
        cb.construct(
            UpdateEntityDto.class,
            update.get(AbstractBaseEntity_.id),
            update.get(Update_.updateId),
            update.get(Update_.type),
            update.get(Update_.payload),
            cb.selectCase().when(update.get(Update_.seenAt).isNotNull(), true).otherwise(false),
            update.get(Update_.createdAt)));

    return super.findAll(update, query, cq, u -> new UpdateCursor(u.id(), u.createdAt()));
  }
}
