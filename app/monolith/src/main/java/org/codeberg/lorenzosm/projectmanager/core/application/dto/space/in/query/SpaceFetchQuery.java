/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;

public record SpaceFetchQuery(
    @Nonnull SpaceIdExt spaceId, @Nonnull SpaceFetchOptions fetchOptions) {

  public SpaceFetchQuery {
    Objects.requireNonNull(spaceId);
    Objects.requireNonNull(fetchOptions);
  }
}
