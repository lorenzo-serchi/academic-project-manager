/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.i18n;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.core.HttpHeaders;
import java.util.Locale;

final class LocaleResolver {

  private LocaleResolver() {
    // This utility class should not be instantiated
  }

  static @Nonnull Locale resolveLocaleFromHeaders(@Nonnull HttpHeaders httpHeaders) {
    return httpHeaders.getAcceptableLanguages().stream()
        .filter(locale -> locale.getLanguage().equals("*"))
        .findFirst()
        .orElse(Locale.getDefault());
  }
}
