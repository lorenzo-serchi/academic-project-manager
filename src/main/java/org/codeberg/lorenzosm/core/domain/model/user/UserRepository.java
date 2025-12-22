/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.user;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import java.util.Set;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;

public interface UserRepository extends BaseRepository<User> {

  Optional<User> findById(@Nonnull UserId userId, @Nonnull EntityLoadStrategy<User> loadStrategy);

  @Nonnull
  Set<User> findByIds(@Nonnull Set<UserId> userIds, @Nonnull EntityLoadStrategy<User> loadStrategy);

  Optional<User> findByEmail(
      @Nonnull String email, @Nonnull EntityLoadStrategy<User> loadStrategy);

  Optional<User> findByUsername(
      @Nonnull String username, @Nonnull EntityLoadStrategy<User> loadStrategy);
}
