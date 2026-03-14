/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.faq;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqCursor;
import org.codeberg.lorenzosm.core.application.services.faq.internal.FaqEntityDto;
import org.codeberg.lorenzosm.core.application.services.faq.internal.FaqQueryRepository;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqAnswer_;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqId;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqRepository;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq_;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.Space_;

@TransactionScoped
public class JpaFaqRepository extends JpaBaseRepository<Faq, FaqCursor>
    implements FaqRepository, FaqQueryRepository {

  private final JpaFaqUtils faqUtils;
  private final JpaUtils jpaUtils;

  @Inject
  public JpaFaqRepository(
      @Nonnull JpaFaqSpecificationMapper specificationMapper,
      @Nonnull JpaFaqSortRuleMapper sortRuleMapper,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig repositoryConfig,
      @Nonnull JpaFaqUtils faqUtils,
      @Nonnull JpaUtils jpaUtils) {
    super(specificationMapper, sortRuleMapper, Faq.class, em, repositoryConfig);
    this.faqUtils = faqUtils;
    this.jpaUtils = jpaUtils;
  }

  @Override
  public Optional<Faq> findById(
      @Nonnull FaqId faqId, @Nonnull EntityLoadStrategy<Faq> loadStrategy) {
    final TypedQuery<Faq> q =
        em.createQuery("""
                SELECT f
                FROM Faq f
                WHERE f.faqId = :faqId
                """, Faq.class)
            .setParameter("faqId", faqId);
    Faq faq = null;
    try {
      faq = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(faq);
  }

  @Override
  public @Nonnull CursoredPage<FaqEntityDto> findAll(
      @Nonnull Query<Faq, FaqCursor> query, @Nullable Integer answerSummaryCutoff) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    final CriteriaQuery<FaqEntityDtoPartial> cq = cb.createQuery(FaqEntityDtoPartial.class);

    final Root<Faq> faq = cq.from(Faq.class);
    cq.select(
        cb.construct(
            FaqEntityDtoPartial.class,
            faq.get(AbstractBaseEntity_.id),
            faq.get(Faq_.faqId),
            faq.get(Faq_.question),
            jpaUtils.truncateWithEllipsis(
                faq.get(Faq_.answer).get(FaqAnswer_.answerText), answerSummaryCutoff, cb),
            faq.get(Faq_.drafted),
            faq.get(Faq_.createdAt),
            faq.get(Faq_.modifiedAt),
            faq.get(Faq_.space).get(Space_.spaceId)));

    final CursoredPage<FaqEntityDtoPartial> faqsPartial =
        super.findAll(faq, query, cq, f -> new FaqCursor(f.id, f.question.getText(), f.createdAt));

    // fetch the labels
    final Set<Long> faqIds =
        faqsPartial.getData().stream().map(FaqEntityDtoPartial::id).collect(Collectors.toSet());
    final Map<Long, Set<LabelEntityDto>> faqLabels = faqUtils.getFaqLabels(faqIds, em);

    // build the complete page
    final List<FaqEntityDto> faqs = new ArrayList<>();
    for (FaqEntityDtoPartial faqPartial : faqsPartial.getData()) {
      final Set<LabelEntityDto> labels = faqLabels.get(faqPartial.id);
      faqs.add(
          new FaqEntityDto(
              faqPartial.id,
              faqPartial.faqId,
              faqPartial.question,
              faqPartial.answerSummary,
              faqPartial.drafted,
              faqPartial.createdAt,
              faqPartial.modifiedAt,
              faqPartial.spaceId,
              labels != null ? labels : emptySet()));
    }

    return CursoredPage.<FaqEntityDto>newBuilder()
        .data(faqs)
        .nextCursor(faqsPartial.nextCursor())
        .build();
  }

  public record FaqEntityDtoPartial(
      @Nonnull Long id,
      @Nonnull FaqId faqId,
      @Nonnull FaqQuestion question,
      @Nonnull String answerSummary,
      @Nonnull Boolean drafted,
      @Nonnull Instant createdAt,
      @Nonnull Instant modifiedAt,
      @Nonnull SpaceId spaceId)
      implements EntityDto {}
}
