/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.i18n;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.core.HttpHeaders;
import java.util.Locale;

final class LocaleResolver {

  private LocaleResolver() {}

  static @Nonnull Locale resolveLocaleFromHeaders(@Nonnull HttpHeaders httpHeaders) {
    return httpHeaders.getAcceptableLanguages().stream()
        .filter(locale -> locale.getLanguage().equals("*"))
        .findFirst()
        .orElse(Locale.getDefault());
  }
}
