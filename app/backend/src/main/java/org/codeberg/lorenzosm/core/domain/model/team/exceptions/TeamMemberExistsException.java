/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.team.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;

// FIXME: [Clean Architecture] put in TeamMemberException. This exists solely to aid the Rest layer
// (maps to 409).
public class TeamMemberExistsException extends EntityExistsException {

  @Serial private static final long serialVersionUID = 4976576584398453354L;

  private TeamMemberExistsException(@Nonnull TeamMemberExistsError error) {
    super(error);
  }

  public static @Nonnull TeamMemberExistsException ofGeneric() {
    return new TeamMemberExistsException(TeamMemberExistsError.GENERIC);
  }

  public enum TeamMemberExistsError implements EntityExistsError {
    GENERIC("team_member.exists");

    private final String errorId;

    TeamMemberExistsError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
