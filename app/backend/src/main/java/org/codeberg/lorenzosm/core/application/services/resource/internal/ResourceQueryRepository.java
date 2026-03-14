/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.resource.internal;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceCursor;
import org.codeberg.lorenzosm.core.application.dto.resource.out.FileDto;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;

public interface ResourceQueryRepository extends QueryRepository<Resource> {

  @Nonnull
  CursoredPage<ResourceEntityDto> findAll(@Nonnull Query<Resource, ResourceCursor> query);

  Optional<FileDto> downloadById(@Nonnull ResourceId resourceId);
}
