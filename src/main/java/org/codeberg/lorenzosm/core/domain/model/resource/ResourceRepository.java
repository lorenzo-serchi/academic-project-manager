/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import java.util.Optional;
import org.codeberg.lorenzosm.common.domain.model.repositories.BaseRepository;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.application.dto.resource.out.FileDto;

public interface ResourceRepository extends BaseRepository<Resource> {

  Optional<Resource> findById(
      @Nonnull ResourceId resourceId, @Nonnull EntityLoadStrategy<Resource> loadStrategy);

  Optional<FileDto> downloadById(@Nonnull ResourceId resourceId);
}
