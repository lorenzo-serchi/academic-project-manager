/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;

// FIXME: [Clean Architecture] put in SpaceMemberException. This exists solely to aid the Rest layer
// (maps to 409).
public class SpaceMemberExistsException extends EntityExistsException {

  @Serial private static final long serialVersionUID = -7556117079553595805L;

  private SpaceMemberExistsException(@Nonnull SpaceMemberExistsError error, Serializable... args) {
    super(error, args);
  }

  public static @Nonnull SpaceMemberExistsException ofGeneric() {
    return new SpaceMemberExistsException(SpaceMemberExistsError.GENERIC);
  }

  public enum SpaceMemberExistsError implements EntityExistsError {
    GENERIC("space_member.exists");

    private final String errorId;

    SpaceMemberExistsError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
