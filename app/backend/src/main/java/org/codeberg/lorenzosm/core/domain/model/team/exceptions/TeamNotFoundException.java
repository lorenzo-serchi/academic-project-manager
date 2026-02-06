/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.exceptions;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.team.TeamId;

// FIXME: [Clean Architecture] put in TeamException. This exists solely to aid the Rest layer
// (maps to 404).
public class TeamNotFoundException extends EntityNotFoundException {

  private static final String MESSAGE_ID = "team.not_found";

  public TeamNotFoundException() {
    super(MESSAGE_ID);
  }

  public TeamNotFoundException(@Nonnull TeamId teamId) {
    super(MESSAGE_ID, teamId.asString());
  }

  public TeamNotFoundException(@Nonnull String teamId) {
    super(MESSAGE_ID, teamId);
  }
}
