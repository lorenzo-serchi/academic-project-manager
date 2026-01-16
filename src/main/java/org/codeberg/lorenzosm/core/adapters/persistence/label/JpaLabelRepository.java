/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.label;

import static java.util.Collections.emptySet;
import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.labelHasName;
import static org.codeberg.lorenzosm.core.application.dto.label.in.LabelSpecification.spaceOfTheLabelHasId;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

@TransactionScoped
public class JpaLabelRepository extends JpaBaseRepository<Label>
    implements LabelRepository, LabelQueryRepository {

  private final LabelProjector labelProjector;

  @Inject
  public JpaLabelRepository(
      @Nonnull JpaLabelSpecificationMapper specificationMapper,
      @Nonnull JpaLabelSortRuleMapper sortRuleMapper,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig repositoryConfig,
      @Nonnull LabelProjector labelProjector) {
    super(specificationMapper, sortRuleMapper, Label.class, em, repositoryConfig);
    this.labelProjector = labelProjector;
  }

  @Override
  public Optional<Label> findById(
      @Nonnull LabelId labelId, @Nonnull EntityLoadStrategy<Label> loadStrategy) {
    final TypedQuery<Label> q =
        em.createQuery("""
                SELECT l
                FROM Label l
                WHERE l.labelId = :labelId
                """, Label.class)
            .setParameter("labelId", labelId);
    Label label = null;
    try {
      label = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(label);
  }

  @Override
  public @Nonnull Set<Label> findByIdsInSpace(
      @Nonnull Set<LabelId> labelIds,
      @Nonnull SpaceId spaceId,
      @Nonnull EntityLoadStrategy<Label> loadStrategy) {
    if (labelIds.isEmpty()) {
      return emptySet();
    }
    final TypedQuery<Label> q =
        em.createQuery("""
                SELECT l
                FROM Label l JOIN l.space s
                WHERE l.labelId IN :labelIds
                  AND s.spaceId = :spaceId
                """, Label.class)
            .setParameter("labelIds", labelIds)
            .setParameter("spaceId", spaceId);
    return super.applyLoadStrategy(q, loadStrategy).getResultStream().collect(Collectors.toSet());
  }

  @Override
  public @Nonnull Set<Label> findOfTask(
      @Nonnull TaskId taskId, @Nonnull EntityLoadStrategy<Label> loadStrategy) {
    final TypedQuery<Label> q =
        em.createQuery(
                """
                SELECT l
                FROM Task t JOIN t.labels l
                WHERE t.taskId = :taskId
                """,
                Label.class)
            .setParameter("taskId", taskId);
    return super.applyLoadStrategy(q, loadStrategy).getResultStream().collect(Collectors.toSet());
  }

  @Override
  public boolean existsByNameInSpace(@Nonnull SpaceId spaceId, @Nonnull LabelName name) {
    return super.exists(labelHasName(name).and(spaceOfTheLabelHasId(spaceId)));
  }

  @Override
  public @Nonnull CursoredPage<LabelEntityDto> findAll(@Nonnull Query<Label> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    final CriteriaQuery<LabelEntityDto> cq = cb.createQuery(LabelEntityDto.class);

    final Root<Label> label = cq.from(Label.class);
    cq.select(labelProjector.project(label, cb));

    return super.findAll(label, query, cq, LabelEntityDto::id);
  }
}
