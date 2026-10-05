/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.command.TeamMemberUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.teammember.out.TeamMemberDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

public interface TeamMemberService extends ApplicationService<TeamMember> {

  @Nonnull
  TeamMemberDto updateTeamMember(
      @Nonnull TeamMemberUpdateCommand updateCmd, @Nonnull TeamMemberFetchOptions fetchOptions);

  void tombstoneTeamMember(@Nonnull TeamMemberIdExt teamMemberId);

  @Nonnull
  CursoredPageDto<TeamMemberDto> listTeamMembers(@Nonnull TeamMemberListQuery query);

  @Nonnull
  TeamMemberDto getTeamMember(@Nonnull TeamMemberFetchQuery query);
}
