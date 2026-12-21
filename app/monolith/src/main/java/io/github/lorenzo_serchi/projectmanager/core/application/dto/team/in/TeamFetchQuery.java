/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;

public record TeamFetchQuery(@Nonnull TeamIdExt teamId, @Nonnull TeamFetchOptions fetchOptions) {

  public TeamFetchQuery {
    Objects.requireNonNull(teamId);
    Objects.requireNonNull(fetchOptions);
  }
}
