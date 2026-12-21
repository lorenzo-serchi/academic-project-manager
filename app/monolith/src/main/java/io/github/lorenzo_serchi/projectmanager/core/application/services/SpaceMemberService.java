/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;

public interface SpaceMemberService extends ApplicationService<SpaceMember> {

  @Nonnull
  SpaceMemberDto createSpaceMember(
      @Nonnull SpaceMemberCreationCommand creationCmd,
      @Nonnull SpaceMemberFetchOptions fetchOptions);

  @Nonnull
  SpaceMemberDto updateSpaceMember(
      @Nonnull SpaceMemberUpdateCommand updateCmd, @Nonnull SpaceMemberFetchOptions fetchOptions);

  void leaveSpace(@Nonnull SpaceMemberIdExt spaceMemberId);

  @Nonnull
  CursoredPageDto<SpaceMemberDto> listSpaceMembers(@Nonnull SpaceMemberListQuery query);

  @Nonnull
  SpaceMemberDto getSpaceMember(@Nonnull SpaceMemberFetchQuery query);
}
