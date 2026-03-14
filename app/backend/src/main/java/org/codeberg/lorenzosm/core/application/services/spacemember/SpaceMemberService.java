/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.spacemember;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.CreateSpaceMemberCommand;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.GetSpaceMemberQuery;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberCursor;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions.SpaceMemberException;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;

public interface SpaceMemberService extends ApplicationService<SpaceMember> {

  /**
   * Creates a space member based on the {@code createCommand}.
   *
   * @throws SpaceNotFoundException if the target space is not found.
   * @throws UserNotFoundException if the user associated with the space member is not found.
   * @throws SpaceMemberException on business logic violations.
   */
  @Nonnull
  SpaceMemberDto createSpaceMember(@Nonnull CreateSpaceMemberCommand createCommand);

  /** Lists space members by applying the supplied {@code query}. */
  @Nonnull
  CursoredPageDto<SpaceMemberDto> listSpaceMembers(
      @Nonnull Query<SpaceMember, SpaceMemberCursor> query);

  @Nonnull
  SpaceMemberDto getSpaceMember(@Nonnull GetSpaceMemberQuery query);
}
