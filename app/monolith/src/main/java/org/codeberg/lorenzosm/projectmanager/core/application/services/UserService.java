/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.command.UserReadModelSynchronizationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.command.UserUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.query.UserFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.query.UserFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.query.UserListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.out.UserDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public interface UserService extends ApplicationService<User> {

  void syncUserReadModel(@Nonnull UserReadModelSynchronizationCommand creationCmd);

  @Nonnull
  UserDto updateUser(@Nonnull UserUpdateCommand updateCmd, @Nonnull UserFetchOptions fetchOptions);

  boolean tombstoneUser(@Nonnull UserIdExt userId);

  @Nonnull
  CursoredPageDto<UserDto> listUsers(@Nonnull UserListQuery query);

  @Nonnull
  UserDto getUser(@Nonnull UserFetchQuery query);
}
