/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.command.ResourceCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.command.ResourceLabelAssignmentCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.command.ResourceUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.query.FileDownloadQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.query.ResourceFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.in.query.ResourceListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.out.FileDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.out.ResourceCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resource.out.ResourceDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.ResourceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public interface ResourceService extends ApplicationService<Resource> {

  @Nonnull
  ResourceDto createResource(
      @Nonnull ResourceCreationCommand creationCmd, @Nonnull ResourceFetchOptions fetchOptions);

  @Nonnull
  ResourceDto updateResource(
      @Nonnull ResourceUpdateCommand updateCmd, @Nonnull ResourceFetchOptions fetchOptions);

  void addLabelToResource(@Nonnull ResourceLabelAssignmentCommand labelAssignmentCmd);

  void removeLabelFromResource(@Nonnull ResourceLabelAssignmentCommand labelRemovalCmd);

  void tombstoneResource(@Nonnull ResourceIdExt resourceId, @Nonnull UserIdExt actorUserId);

  @Nonnull
  ResourceDto getResource(@Nonnull ResourceFetchQuery query);

  @Nonnull
  FileDto downloadFile(@Nonnull FileDownloadQuery query);

  @Nonnull
  CursoredPageDto<ResourceDto> listResources(@Nonnull ResourceListQuery query);

  @Nonnull
  ResourceCapabilities<DomainCapability> getCapabilities(
      @Nonnull ResourceIdExt resourceId, @Nullable UserIdExt userId);
}
