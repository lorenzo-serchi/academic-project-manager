/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import jakarta.annotation.Nonnull;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.FileDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;

public interface ResourceQueryRepository
    extends QueryRepository<Resource, ResourceEntityDto, ResourceListQuery> {

  Optional<FileDto> downloadById(@Nonnull ResourceIdExt resourceId);

  @Nonnull
  Map<Long, CursoredPage<ResourceEntityDto>> findAllChildrenGroupedByParent(
      @Nonnull Specification<Resource> parentSpecification,
      @Nonnull List<ResourceSortRule> childrenSortRules,
      int limitPerPage);
}
