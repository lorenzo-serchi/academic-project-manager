/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.faq;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelSpecification.labelIsNotTombstoned;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Join;
import jakarta.transaction.TransactionScoped;
import java.util.Map;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.label.JpaLabelRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqListOptionalField;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.FaqQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.FaqEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.LabelEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq.FaqLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqLabelAssignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqLabelAssignment.FaqLabelAssignmentId;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqLabelAssignment_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq_;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;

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
