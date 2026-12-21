/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.util;

import jakarta.annotation.Nonnull;

public interface CryptoService {

  @Nonnull
  byte[] encrypt(@Nonnull byte[] plainText);

  @Nonnull
  byte[] decrypt(@Nonnull byte[] cipherText);
}
