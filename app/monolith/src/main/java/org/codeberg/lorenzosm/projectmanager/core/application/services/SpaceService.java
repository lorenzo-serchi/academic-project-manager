/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.command.SpaceCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.command.SpaceUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query.SpaceCapabilitiesFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query.SpaceFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query.SpaceFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.out.SpaceCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.out.SpaceDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.out.stats.SpaceStatisticsDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacestatistic.in.SpaceStatisticsFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;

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
