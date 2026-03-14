/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.inbox;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateCursor;
import org.codeberg.lorenzosm.core.application.services.inbox.internal.UpdateEntityDto;
import org.codeberg.lorenzosm.core.application.services.inbox.internal.UpdateQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateRepository;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update_;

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
