/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;

public final class TestUtils {

  /** Randomly inserts the provided {@code substring} at a random point in {@code original}. */
  public static @Nonnull String insertSubstring(
      @Nonnull String original, @Nonnull String substring, @Nonnull GenerationContext ctx) {
    final int startIndex = ctx.faker().random().nextInt(0, original.length() - substring.length());
    final int endIndex = startIndex + substring.length();
    return new StringBuilder(original).replace(startIndex, endIndex, substring).toString();
  }

  /**
   * Randomly inserts and randomly capitalizes characters in the provided {@code substring} at a
   * random point in {@code original}.
   */
  public static @Nonnull String insertSubstringWithRandomCapitalization(
      @Nonnull String original, @Nonnull String substring, @Nonnull GenerationContext ctx) {
    final int startIndex = ctx.faker().random().nextInt(0, original.length() - substring.length());
    final int endIndex = startIndex + substring.length();
    final StringBuilder capitalizedSubstring = new StringBuilder();
    for (char c : substring.toCharArray()) {
      capitalizedSubstring.append(
          ctx.rng().nextBoolean() ? Character.toUpperCase(c) : Character.toLowerCase(c));
    }
    return new StringBuilder(original)
        .replace(startIndex, endIndex, capitalizedSubstring.toString())
        .toString();
  }
}
