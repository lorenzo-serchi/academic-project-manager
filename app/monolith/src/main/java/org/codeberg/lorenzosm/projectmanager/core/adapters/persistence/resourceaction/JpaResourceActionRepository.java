/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.resourceaction;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.ResourceActionQueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.ResourceActionEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction.ResourceActionLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction_;

@TransactionScoped
public class JpaResourceActionRepository
    extends JpaAbstractRepository<ResourceAction, ResourceActionIdExt, ResourceActionLoadableField>
    implements ResourceActionRepository, ResourceActionQueryRepository {

  private final JpaResourceActionSpecificationMapper specificationMapper;
  private final JpaResourceActionSortRuleMapper sortRuleMapper;
  private final JpaResourceActionProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaResourceActionRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaResourceActionSpecificationMapper specificationMapper,
      @Nonnull JpaResourceActionSortRuleMapper sortRuleMapper,
      @Nonnull JpaResourceActionProjectionBundle defaultProjectionBundle) {
    super(
        ResourceAction.class,
        ResourceActionSpecification::actionIdIs,
        null,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  @Override
  public @Nonnull CursoredPage<ResourceActionEntityDto> findAll(
      @Nonnull ResourceActionListQuery query) {
    return jpaUtils.findAll(
        query,
        specificationMapper,
        sortRuleMapper,
        defaultProjectionBundle,
        OptionalFieldsJob.from(query).build(),
        ResourceAction.class);
  }

  @Override
  protected @Nonnull EntityGraph<ResourceAction> toEntityGraph(
      @Nonnull Set<ResourceActionLoadableField> fieldsToLoad) {
    final EntityGraph<ResourceAction> graph = em.createEntityGraph(ResourceAction.class);
    for (ResourceActionLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case RESOURCE -> graph.addAttributeNode(ResourceAction_.resource);
          };
    }
    return graph;
  }
}
