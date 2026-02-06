/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;

// FIXME: [Clean Architecture] put in SpaceException. This exists solely to aid the Rest layer
// (maps to 409).
public class SpaceExistsException extends EntityExistsException {

  @Serial private static final long serialVersionUID = 1419670749312702329L;

  private SpaceExistsException(@Nonnull SpaceExistsError spaceExistsError, Serializable... args) {
    super(spaceExistsError, args);
  }

  public static @Nonnull SpaceExistsException ofSpaceName(@Nonnull SpaceName name) {
    return new SpaceExistsException(SpaceExistsError.SPACE_NAME, name.getText());
  }

  public enum SpaceExistsError implements EntityExistsError {
    SPACE_NAME("space.name.exists");

    private final String errorId;

    SpaceExistsError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
