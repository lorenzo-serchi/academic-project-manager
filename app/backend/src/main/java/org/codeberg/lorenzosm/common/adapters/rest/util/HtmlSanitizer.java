/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.util;

import jakarta.annotation.Nonnull;

public interface HtmlSanitizer {

  @Nonnull
  String sanitize(@Nonnull String htmlString);
}
