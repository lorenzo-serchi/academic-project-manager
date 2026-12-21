/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.i18n;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public interface LocalizationService {

  @Nullable
  String getLocalizedMessage(@Nonnull String messageKey);

  @Nullable
  String getLocalizedMessage(@Nonnull String messageKey, @Nonnull Object... args);
}
