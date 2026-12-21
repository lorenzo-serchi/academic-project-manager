/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.command.TeamMemberUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;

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
