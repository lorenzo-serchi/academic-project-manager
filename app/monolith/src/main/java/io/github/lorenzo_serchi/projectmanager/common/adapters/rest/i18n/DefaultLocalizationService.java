/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.i18n;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RequestScoped
public class DefaultLocalizationService implements LocalizationService {

  private static final String DEFAULT_BUNDLE_NAME = "messages";
  private static final Logger log = LoggerFactory.getLogger(DefaultLocalizationService.class);
  private final Locale locale;

  public DefaultLocalizationService(@Context HttpHeaders httpHeaders) {
    this.locale = LocaleResolver.resolveLocaleFromHeaders(httpHeaders);
  }

  @Override
  public @Nullable String getLocalizedMessage(@Nonnull String messageKey) {
    return getPattern(messageKey);
  }

  @Override
  public @Nullable String getLocalizedMessage(@Nonnull String messageKey, @Nonnull Object... args) {
    final String pattern = getPattern(messageKey);
    return pattern != null ? MessageFormat.format(pattern, args) : null;
  }

  private @Nullable String getPattern(@Nonnull String messageKey) {
    final ResourceBundle resourceBundle;
    try {
      resourceBundle = ResourceBundle.getBundle(DEFAULT_BUNDLE_NAME, locale);
    } catch (MissingResourceException e) {
      log.warn(
          "Could not find resource bundle '{}' for locale '{}'.",
          DEFAULT_BUNDLE_NAME,
          locale.toLanguageTag());
      return null;
    }

    try {
      return resourceBundle.getString(messageKey);
    } catch (MissingResourceException e) {
      log.warn(
          "Could not find key '{}' in resource bundle '{}' for locale '{}'.",
          messageKey,
          DEFAULT_BUNDLE_NAME,
          locale.toLanguageTag());
      return null;
    }
  }
}
