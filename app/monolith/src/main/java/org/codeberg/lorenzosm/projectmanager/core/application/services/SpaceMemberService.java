/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;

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
