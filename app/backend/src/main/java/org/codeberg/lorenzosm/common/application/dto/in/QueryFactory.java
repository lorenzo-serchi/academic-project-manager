/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.in;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.domain.model.space.Space;

public final class QueryFactory {

  private QueryFactory() {}

  public static @Nonnull Query.Builder<Space, SpaceCursor> newSpaceQuery() {
    return Query.newBuilder(new SpaceCursor());
  }
}
