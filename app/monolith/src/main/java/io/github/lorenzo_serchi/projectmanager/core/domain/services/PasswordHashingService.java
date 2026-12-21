/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;

// FIXME [clean-architecture] this is a Security/AuthZ concern. It does not belong in the Domain.
public interface PasswordHashingService {

  String hash(@Nonnull String plainPassword);

  boolean verify(@Nonnull String plainPassword, @Nonnull String storedHash);
}
