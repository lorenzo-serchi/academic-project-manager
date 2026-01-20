/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

// FIXME: [Clean Architecture] put in SpaceException. This exists solely to aid the Rest layer
// (maps to 404).
public class SpaceNotFoundException extends EntityNotFoundException {

  @Serial
  private static final long serialVersionUID = 425846056815718851L;

  private static final String MESSAGE_ID = "space.not_found";

  public SpaceNotFoundException() {
    super(MESSAGE_ID);
  }

  public SpaceNotFoundException(@Nonnull String spaceId) {
    super(MESSAGE_ID, spaceId);
  }

  public SpaceNotFoundException(@Nonnull SpaceId spaceId) {
    super(MESSAGE_ID, spaceId.asString());
  }
}
