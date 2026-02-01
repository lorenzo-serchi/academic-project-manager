/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.faq;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.services.faq.internal.FaqEntityDto;
import org.codeberg.lorenzosm.core.application.services.faq.internal.FaqQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqAnswer_;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqRepository;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq_;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;

@TransactionScoped
public class JpaFaqRepository extends JpaBaseRepository<Faq>
    implements FaqRepository, FaqQueryRepository {

  @Inject
  public JpaFaqRepository(
      @Nonnull JpaFaqSpecificationMapper specificationMapper,
      @Nonnull JpaFaqSortRuleMapper sortRuleMapper,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig repositoryConfig) {
    super(specificationMapper, sortRuleMapper, Faq.class, em, repositoryConfig);
  }

  @Override
  public @Nonnull CursoredPage<FaqEntityDto> findAll(
      @Nonnull Query<Faq> query, @Nullable Integer answerSummaryCutoff) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    final CriteriaQuery<FaqEntityDto> cq = cb.createQuery(FaqEntityDto.class);

    final Root<Faq> faq = cq.from(Faq.class);
    cq.select(
        cb.construct(
            FaqEntityDto.class,
            faq.get(AbstractBaseEntity_.id),
            faq.get(Faq_.faqId),
            faq.get(Faq_.question),
            JpaUtils.truncateWithEllipsis(
                faq.get(Faq_.answer).get(FaqAnswer_.answerText), answerSummaryCutoff, cb),
            faq.get(Faq_.drafted),
            faq.get(Faq_.createdAt),
            faq.get(Faq_.modifiedAt),
            faq.get(Faq_.space).get(Space_.spaceId)));

    return super.findAll(faq, query, cq, FaqEntityDto::id);
  }
}
