/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.resource;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.common.util.CursoredPage;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.adapters.persistence.spacemember.SpaceMemberProjector;
import org.codeberg.lorenzosm.core.application.services.resource.internal.ResourceEntityDto;
import org.codeberg.lorenzosm.core.application.services.resource.internal.ResourceQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceData_;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceRepository;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource_;
import org.codeberg.lorenzosm.core.domain.model.task.Task_;

public class JpaResourceRepository extends JpaBaseRepository<Resource>
    implements ResourceRepository, ResourceQueryRepository {

  private final SpaceMemberProjector spaceMemberProjector;

  @Inject
  public JpaResourceRepository(
      @Nonnull SpaceMemberProjector spaceMemberProjector,
      @Nonnull JpaResourceSpecificationMapper specificationMapper,
      @Nonnull JpaResourceSortRuleMapper sortRuleMapper,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config) {
    super(specificationMapper, sortRuleMapper, Resource.class, em, config);
    this.spaceMemberProjector = spaceMemberProjector;
  }

  @Override
  public @Nonnull CursoredPage<ResourceEntityDto> findAll(@Nonnull Query<Resource> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    final CriteriaQuery<ResourceEntityDto> cq = cb.createQuery(ResourceEntityDto.class);

    final Root<Resource> resource = cq.from(Resource.class);
    cq.select(
        cb.construct(
            ResourceEntityDto.class,
            resource.get(AbstractBaseEntity_.id),
            resource.get(Resource_.resourceId),
            resource.join(Resource_.task).get(Task_.taskId),
            resource.get(Resource_.folder),
            resource.get(Resource_.name),
            resource.get(Resource_.path),
            resource.join(Resource_.data).get(ResourceData_.mediaType),
            resource.join(Resource_.data).get(ResourceData_.size),
            spaceMemberProjector.project(resource.join(Resource_.creator), cb),
            resource.get(Resource_.createdAt)));

    return super.findAll(resource, query, cq, ResourceEntityDto::id);
  }
}
