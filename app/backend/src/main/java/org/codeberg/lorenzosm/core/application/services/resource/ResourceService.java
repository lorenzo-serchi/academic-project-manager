/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.resource;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.resource.in.CreateResourceCommand;
import org.codeberg.lorenzosm.core.application.dto.resource.in.DownloadFileQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.GetResourceQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceCursor;
import org.codeberg.lorenzosm.core.application.dto.resource.out.FileDto;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceDto;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;

public interface ResourceService extends ApplicationService<Resource> {

  @Nonnull
  ResourceDto createResource(@Nonnull CreateResourceCommand createCommand);

  @Nonnull
  ResourceDto getResource(@Nonnull GetResourceQuery query);

  @Nonnull
  FileDto downloadFile(@Nonnull DownloadFileQuery query);

  @Nonnull
  CursoredPageDto<ResourceSummaryDto> listResources(@Nonnull Query<Resource, ResourceCursor> query);
}
