/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public record SpaceCapabilitiesFetchQuery(
    @Nonnull SpaceIdExt spaceId,
    @Nullable UserIdExt userId,
    @Nonnull Set<SpaceCapabilityCategory> capabilityCategoriesToInclude) {

  public SpaceCapabilitiesFetchQuery {
    Objects.requireNonNull(spaceId);
    Objects.requireNonNull(capabilityCategoriesToInclude);
  }
}
