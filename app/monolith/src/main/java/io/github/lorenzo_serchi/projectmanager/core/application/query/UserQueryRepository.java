/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.UserEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

public interface UserQueryRepository extends QueryRepository<User, UserEntityDto, UserListQuery> {}
