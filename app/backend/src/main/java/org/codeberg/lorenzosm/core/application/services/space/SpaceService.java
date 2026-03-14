/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.space;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.space.in.CreateSpaceCommand;
import org.codeberg.lorenzosm.core.application.dto.space.in.GetSpaceQuery;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.application.dto.space.in.UpdateSpaceCommand;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceDto;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceException;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;

public interface SpaceService extends ApplicationService<Space> {

  /**
   * Creates a space and a space member (the space organizer) based on the {@code createCommand}.
   *
   * @throws UserNotFoundException if the user, creator of the space, is not found.
   * @throws SpaceException on business logic violations.
   */
  @Nonnull
  SpaceDto createSpace(@Nonnull CreateSpaceCommand createCommand);

  /** Lists spaces by applying the supplied {@code query}. */
  @Nonnull
  CursoredPageDto<SpaceSummaryDto> listSpaces(@Nonnull Query<Space, SpaceCursor> query);

  /** Fetches a space according to the specified {@code query}. */
  @Nonnull
  SpaceDto getSpace(@Nonnull GetSpaceQuery getQuery);

  /**
   * Updates a space's "CRUD attributes" based on the given {@code updateCommand}.
   *
   * @throws SpaceNotFoundException if the space is not found.
   * @throws SpaceException on business logic violations.
   */
  @Nonnull
  SpaceDto updateSpace(@Nonnull UpdateSpaceCommand updateCommand);

  /**
   * Increase the space members count for the target space.
   *
   * @throws SpaceNotFoundException if the space is not found
   */
  void increaseSpaceMembersCount(@Nonnull SpaceId spaceId);

  // TODO: remove (unused)
  /** Synchronizes space members count for the given space. */
  void synchronizeSpaceMembersCount(@Nonnull SpaceId spaceId);
}
