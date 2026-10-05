/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import jakarta.annotation.Nonnull;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.query.ResourceListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.query.ResourceSortRule;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.out.FileDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.ResourceEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;

public interface ResourceQueryRepository
    extends QueryRepository<Resource, ResourceEntityDto, ResourceListQuery> {

  Optional<FileDto> downloadById(@Nonnull ResourceIdExt resourceId);

  @Nonnull
  Map<Long, CursoredPage<ResourceEntityDto>> findAllChildrenGroupedByParent(
      @Nonnull Specification<Resource> parentSpecification,
      @Nonnull List<ResourceSortRule> childrenSortRules,
      int limitPerPage);
}
