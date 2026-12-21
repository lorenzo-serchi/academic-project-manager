/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.faq;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsNotTombstoned;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Join;
import jakarta.transaction.TransactionScoped;
import java.util.Map;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label.JpaLabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.FaqQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.FaqEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq.FaqLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqLabelAssignment.FaqLabelAssignmentId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;

@TransactionScoped
public class JpaFaqRepository extends JpaAbstractRepository<Faq, FaqIdExt, FaqLoadableField>
    implements FaqRepository, FaqQueryRepository {

  private final JpaLabelRepository jpaLabelRepository;
  private final JpaFaqSpecificationMapper specificationMapper;
  private final JpaFaqSortRuleMapper sortRuleMapper;
  private final JpaFaqProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaFaqRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaFaqSpecificationMapper specificationMapper,
      @Nonnull JpaFaqSortRuleMapper sortRuleMapper,
      @Nonnull JpaFaqProjectionBundle defaultProjectionBundle,
      @Nonnull JpaLabelRepository jpaLabelRepository) {
    super(
        Faq.class,
        FaqSpecification::faqIdIs,
        FaqSpecification::faqIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.jpaLabelRepository = jpaLabelRepository;
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  @Override
  public @Nonnull CursoredPage<FaqEntityDto> findAll(@Nonnull FaqListQuery query) {
    final var optionalFieldsJob = OptionalFieldsJob.from(query).build();

    // fetch the page of faqs with a partial projection
    final CursoredPage<FaqEntityDtoPartial> faqsPartialPage =
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            Faq.class);

    // fetch missing data
    final Set<Long> faqDbIds = faqsPartialPage.getFieldSet(FaqEntityDtoPartial::id);
    Map<Long, CursoredPage<LabelEntityDto>> faqLabelsMap = null;
    for (FaqListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
      if (fieldToInclude == FaqListOptionalField.LABELS) {
        faqLabelsMap =
            jpaLabelRepository.findAllGroupedByEntity(
                Faq.class,
                faqDbIds,
                (faq, ctx) -> {
                  final Join<Faq, FaqLabelAssignment> labelAssignments =
                      ctx.join(faq, Faq_.labelAssignments);
                  return ctx.join(labelAssignments, FaqLabelAssignment_.label);
                },
                labelIsNotTombstoned(),
                query.labelsSortRules(),
                query.labelsLimit());
      } else {
        throw new UnhandledOptionalFieldException(fieldToInclude);
      }
    }

    // build the complete page
    return toCompletePage(faqsPartialPage, faqLabelsMap);
  }

  @Override
  protected @Nonnull EntityGraph<Faq> toEntityGraph(@Nonnull Set<FaqLoadableField> fieldsToLoad) {
    final EntityGraph<Faq> graph = em.createEntityGraph(Faq.class);
    for (FaqLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case SPACE -> graph.addAttributeNode(Faq_.space);
            case LABELS ->
                graph
                    .addElementSubgraph(Faq_.labelAssignments)
                    .addAttributeNode(FaqLabelAssignment_.label);
          };
    }
    return graph;
  }

  private @Nonnull CursoredPage<FaqEntityDto> toCompletePage(
      @Nonnull CursoredPage<FaqEntityDtoPartial> faqsPartialPage,
      @Nullable Map<Long, CursoredPage<LabelEntityDto>> faqLabelsMap) {
    return CursoredPage.mappingFrom(
        faqsPartialPage,
        faqPartial ->
            faqPartial
                .toCompleteDtoBuilder()
                .labels(faqLabelsMap != null ? faqLabelsMap.get(faqPartial.id()) : null)
                .build());
  }

  @Override
  public void addFaqLabelAssignment(
      @Nonnull FaqLabelAssignment faqLabelAssignment, int labelsLimit) {
    em.persist(faqLabelAssignment);
    final int affectedCount =
        em.createQuery(
                """
                UPDATE Faq f
                SET f.labelsCount = f.labelsCount + 1
                WHERE f.labelsCount + 1 <= :labelsLimit
                """)
            .setParameter("labelsLimit", labelsLimit)
            .executeUpdate();
    if (affectedCount == 0) {
      throw FaqException.ofLabelsLimitReached(labelsLimit);
    }
  }

  @Override
  public void removeFaqLabelAssignment(@Nonnull Faq faq, @Nonnull Label label) {
    final int affectedCount =
        em.createQuery("DELETE FROM FaqLabelAssignment a WHERE a.id = :faqLabelAssignmentId")
            .setParameter(
                "faqLabelAssignmentId",
                new FaqLabelAssignmentId(faq.getIdNonNull(), label.getIdNonNull()))
            .executeUpdate();
    if (affectedCount > 0) {
      em.createQuery("UPDATE Faq f SET f.labelsCount = f.labelsCount - 1").executeUpdate();
    }
  }
}
