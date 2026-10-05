/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.TeamIdExt;

public record TeamFetchQuery(@Nonnull TeamIdExt teamId, @Nonnull TeamFetchOptions fetchOptions) {

  public TeamFetchQuery {
    Objects.requireNonNull(teamId);
    Objects.requireNonNull(fetchOptions);
  }
}
