/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TeamMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;

public interface TeamMemberQueryRepository
    extends QueryRepository<TeamMember, TeamMemberEntityDto, TeamMemberListQuery> {}
