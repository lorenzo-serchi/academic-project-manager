/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.spacestatistic.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType.SpaceStatisticCategory;

public record SpaceStatisticsFetchQuery(
    @Nonnull SpaceIdExt spaceId, @Nonnull Set<SpaceStatisticCategory> categoriesToInclude) {

  public SpaceStatisticsFetchQuery {
    Objects.requireNonNull(spaceId);
    Objects.requireNonNull(categoriesToInclude);
  }
}
