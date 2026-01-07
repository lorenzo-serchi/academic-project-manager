/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

public class TeamNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "team.not_found";

  public TeamNotFoundException(@Nonnull TeamId teamId) {
    super(MESSAGE_ID, teamId.asString());
  }

  public TeamNotFoundException(@Nonnull String teamId) {
    super(MESSAGE_ID, teamId);
  }
}
