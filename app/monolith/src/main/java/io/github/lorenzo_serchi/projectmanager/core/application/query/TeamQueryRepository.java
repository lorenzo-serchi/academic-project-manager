/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TeamEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;

public interface TeamQueryRepository extends QueryRepository<Team, TeamEntityDto, TeamListQuery> {}
