/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.core.application.dto.user.in.DeleteUserCommand;

public interface IdpService {

  /** Signals the IdP to delete or disable the user. */
  boolean deleteUser(@Nonnull DeleteUserCommand command);
}
