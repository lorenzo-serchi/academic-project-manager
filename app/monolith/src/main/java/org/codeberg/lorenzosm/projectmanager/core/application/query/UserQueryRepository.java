/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.query.UserListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.UserEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;

public interface UserQueryRepository extends QueryRepository<User, UserEntityDto, UserListQuery> {}
