/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public interface TeamService extends ApplicationService<Team> {

  @Nonnull
  TeamDto createTeam(
      @Nonnull TeamCreationCommand creationCmd, @Nonnull TeamFetchOptions fetchOptions);

  @Nonnull
  TeamDto updateTeam(@Nonnull TeamUpdateCommand updateCmd, @Nonnull TeamFetchOptions fetchOptions);

  void tombstoneTeam(@Nonnull TeamIdExt teamId);

  @Nonnull
  CursoredPageDto<TeamDto> listTeams(@Nonnull TeamListQuery query);

  @Nonnull
  TeamDto getTeam(@Nonnull TeamFetchQuery query);
}
