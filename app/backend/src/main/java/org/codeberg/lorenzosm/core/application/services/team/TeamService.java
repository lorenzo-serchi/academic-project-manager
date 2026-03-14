/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.team;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.team.in.CreateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.in.GetTeamQuery;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamCursor;
import org.codeberg.lorenzosm.core.application.dto.team.in.UpdateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public interface TeamService extends ApplicationService<Team> {

  @Nonnull
  TeamDto createTeam(@Nonnull CreateTeamCommand createCommand);

  /** Lists teams by applying the supplied {@code query}. */
  @Nonnull
  CursoredPageDto<TeamSummaryDto> listTeams(@Nonnull Query<Team, TeamCursor> query);

  @Nonnull
  TeamDto getTeam(@Nonnull GetTeamQuery query);

  @Nonnull
  TeamDto updateTeam(@Nonnull UpdateTeamCommand updateCommand);

  void updateTeamLastActiveAt(@Nonnull TeamId teamId, @Nonnull Instant instant);
}
