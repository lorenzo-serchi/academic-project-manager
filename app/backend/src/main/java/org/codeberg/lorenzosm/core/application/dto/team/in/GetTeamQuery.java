/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.team.in;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public record GetTeamQuery(@Nonnull TeamId teamId) {

  public GetTeamQuery {
    Objects.requireNonNull(teamId);
  }
}
