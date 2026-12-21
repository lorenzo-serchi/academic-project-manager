/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.command.UserReadModelSynchronizationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.command.UserUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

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
