/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

public record SpaceFetchQuery(
    @Nonnull SpaceIdExt spaceId, @Nonnull SpaceFetchOptions fetchOptions) {

  public SpaceFetchQuery {
    Objects.requireNonNull(spaceId);
    Objects.requireNonNull(fetchOptions);
  }
}
