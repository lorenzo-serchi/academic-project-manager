/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.services;

import jakarta.annotation.Nonnull;

public interface PasswordHashingService {

  String hash(@Nonnull String password);

  boolean verify(@Nonnull String inputPassword, @Nonnull String passwordHash);
}
