/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.user.internal;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.QueryRepository;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserCursor;
import org.codeberg.lorenzosm.core.domain.model.user.User;

public interface UserQueryRepository extends QueryRepository<User> {

  @Nonnull
  CursoredPage<UserEntityDto> findAll(@Nonnull Query<User, UserCursor> query);
}
