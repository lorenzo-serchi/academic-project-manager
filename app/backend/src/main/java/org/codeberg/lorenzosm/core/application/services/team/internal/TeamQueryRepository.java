/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.team.internal;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamCursor;
import org.codeberg.lorenzosm.core.domain.model.team.Team;

public interface TeamQueryRepository extends QueryRepository<Team> {

  @Nonnull
  CursoredPage<TeamEntityDto> findAll(@Nonnull Query<Team, TeamCursor> query);
}
