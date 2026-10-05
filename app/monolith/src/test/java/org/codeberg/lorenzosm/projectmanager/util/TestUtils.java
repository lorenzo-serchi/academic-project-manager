/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext;

public final class TestUtils {

  /** Randomly inserts the provided {@code substring} at a random point in {@code original}. */
  public static @Nonnull String insertSubstring(
      @Nonnull String original, @Nonnull String substring, @Nonnull GenerationContext ctx) {
    final int startIndex = ctx.faker().random().nextInt(0, original.length() - substring.length());
    final int endIndex = startIndex + substring.length();
    return new StringBuilder(original).replace(startIndex, endIndex, substring).toString();
  }
}
