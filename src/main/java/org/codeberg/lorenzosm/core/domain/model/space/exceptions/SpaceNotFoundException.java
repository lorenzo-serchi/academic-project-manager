/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.space.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public class SpaceNotFoundException extends EntityNotFoundException {

  @Serial
  private static final long serialVersionUID = 425846056815718851L;

  private static final String MESSAGE_ID = "space.not_found";

  public SpaceNotFoundException(@Nonnull String spaceId) {
    super(MESSAGE_ID, spaceId);
  }

  public SpaceNotFoundException(@Nonnull SpaceId spaceId) {
    super(MESSAGE_ID, spaceId.asString());
  }
}
