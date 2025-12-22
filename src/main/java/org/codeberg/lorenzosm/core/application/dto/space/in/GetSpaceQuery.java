/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.space.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public record GetSpaceQuery(@Nonnull SpaceId spaceId) {

  public GetSpaceQuery {
    Objects.requireNonNull(spaceId);
  }
}
