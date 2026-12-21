/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCapabilitiesFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats.SpaceStatisticsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacestatistic.in.SpaceStatisticsFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

public interface SpaceService extends ApplicationService<Space> {

  @Nonnull
  SpaceDto createSpace(
      @Nonnull SpaceCreationCommand creationCmd, @Nonnull SpaceFetchOptions fetchOptions);

  @Nonnull
  SpaceDto updateSpace(
      @Nonnull SpaceUpdateCommand updateCommand, @Nonnull SpaceFetchOptions fetchOptions);

  void tombstoneSpace(@Nonnull SpaceIdExt spaceId);

  @Nonnull
  CursoredPageDto<SpaceDto> listSpaces(@Nonnull SpaceListQuery query);

  @Nonnull
  SpaceDto getSpace(@Nonnull SpaceFetchQuery getQuery);

  @Nonnull
  SpaceCapabilities<DomainCapability> getSpaceDomainCapabilities(
      @Nonnull SpaceCapabilitiesFetchQuery query);

  @Nonnull
  SpaceStatisticsDto getSpaceStatistics(@Nonnull SpaceStatisticsFetchQuery query);
}
