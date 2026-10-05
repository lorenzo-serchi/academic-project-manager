/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;

// FIXME [Clean Architecture] this is a Security/AuthZ concern. It does not belong in the Domain.
public interface PasswordHashingService {

  String hash(@Nonnull String plainPassword);

  boolean verify(@Nonnull String plainPassword, @Nonnull String storedHash);
}
