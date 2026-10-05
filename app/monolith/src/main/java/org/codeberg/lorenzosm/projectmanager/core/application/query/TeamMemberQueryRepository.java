/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.TeamMemberEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;

public interface TeamMemberQueryRepository
    extends QueryRepository<TeamMember, TeamMemberEntityDto, TeamMemberListQuery> {}
