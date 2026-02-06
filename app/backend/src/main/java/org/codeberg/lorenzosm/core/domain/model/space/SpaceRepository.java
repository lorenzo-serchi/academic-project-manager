/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;

public interface SpaceRepository extends BaseRepository<Space> {

  Optional<Space> findById(@Nonnull SpaceId id, @Nonnull EntityLoadStrategy<Space> loadStrategy);

  boolean existsByName(@Nonnull SpaceName name);
}
