/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in.TeamListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TeamEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;

public interface TeamQueryRepository extends QueryRepository<Team, TeamEntityDto, TeamListQuery> {}
