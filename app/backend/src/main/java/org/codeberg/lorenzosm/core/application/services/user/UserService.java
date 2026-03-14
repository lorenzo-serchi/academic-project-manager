/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.user;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.user.in.DeleteUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.GetUserQuery;
import org.codeberg.lorenzosm.core.application.dto.user.in.SynchronizeUserReadModelCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.UpdateUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserCursor;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.user.User;

public interface UserService extends ApplicationService<User> {

  void syncUserReadModel(@Nonnull SynchronizeUserReadModelCommand createCommand);

  @Nonnull
  CursoredPageDto<UserSummaryDto> listUsers(@Nonnull Query<User, UserCursor> query);

  @Nonnull
  UserDto getUser(@Nonnull GetUserQuery query);

  @Nonnull
  UserSummaryDto getUserSummary(@Nonnull GetUserQuery query);

  @Nonnull
  UserDto updateUser(@Nonnull UpdateUserCommand updateCommand);

  /** Signals to delete a user. No guarantees are made on whether the user is actually deleted. */
  boolean deleteUser(@Nonnull DeleteUserCommand deleteCommand);
}
