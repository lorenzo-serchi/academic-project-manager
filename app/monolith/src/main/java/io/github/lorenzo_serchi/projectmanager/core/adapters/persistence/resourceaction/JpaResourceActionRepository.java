/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resourceaction;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.ResourceActionQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceActionEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction.ResourceActionLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction_;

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
