/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public interface UpdateRepository extends BaseRepository<Update> {

  Optional<Update> findByIdForUser(
      @Nonnull UpdateId updateId,
      @Nonnull UserId userId,
      @Nonnull EntityLoadStrategy<Update> loadStrategy);
}
