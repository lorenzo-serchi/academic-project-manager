/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;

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
