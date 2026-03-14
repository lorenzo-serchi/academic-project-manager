/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;

public abstract class AbstractJpaUtils implements JpaUtils {

  @Override
  public @Nonnull Expression<String> truncateWithEllipsis(
      @Nonnull Expression<String> text, @Nullable Integer cutoff, @Nonnull CriteriaBuilder cb) {
    if (cutoff == null) {
      return text;
    }

    final Expression<String> truncated = cb.substring(text, 1, cutoff);
    final Expression<String> truncatedWithEllipsis = cb.concat(truncated, cb.literal("..."));

    return cb.<String>selectCase()
        .when(cb.greaterThanOrEqualTo(cb.length(text), cutoff + 1), truncatedWithEllipsis)
        .otherwise(truncated);
  }

  @Override
  public @Nonnull String getSubstringPattern(
      @Nonnull String substring, char escapeChar, boolean lowercase) {
    final String processed;
    if (lowercase) {
      processed = substring.toLowerCase();
    } else {
      processed = substring;
    }

    return "%" + escapePattern(processed, escapeChar) + "%";
  }

  private @Nonnull String escapePattern(@Nonnull String pattern, char escapeChar) {
    final String escapeString = String.valueOf(escapeChar);
    return pattern
        .replace(escapeString, escapeString + escapeString)
        .replace("%", escapeString + "%")
        .replace("_", escapeString + "_");
  }
}
