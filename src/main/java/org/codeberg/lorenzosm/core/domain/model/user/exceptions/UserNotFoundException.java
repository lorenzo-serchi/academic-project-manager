/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.user.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serial;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

// FIXME: [Clean Architecture] put in UserException. This exists solely to aid the Rest layer (maps
// to 404).
public class UserNotFoundException extends EntityNotFoundException {

  @Serial private static final long serialVersionUID = -490075185313347279L;

  private static final String MESSAGE_ID = "user.not_found";

  public UserNotFoundException(@Nonnull String userId) {
    super(MESSAGE_ID, userId);
  }

  public UserNotFoundException(@Nonnull UserId userId) {
    super(MESSAGE_ID, userId.asString());
  }
}
