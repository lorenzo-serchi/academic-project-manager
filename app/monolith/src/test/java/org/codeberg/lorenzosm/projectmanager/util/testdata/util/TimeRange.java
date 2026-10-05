/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record TimeRange(@Nonnull Instant start, @Nonnull Instant end) {

  public TimeRange {
    Objects.requireNonNull(start);
    Objects.requireNonNull(end);
    if (end.isBefore(start)) {
      throw new IllegalArgumentException("End instant must come after start");
    }
  }

  public static @Nonnull TimeRange of(@Nonnull Instant start, @Nonnull Instant end) {
    return new TimeRange(start, end);
  }

  public static @Nonnull TimeRange of(@Nonnull Instant start, @Nonnull Duration offset) {
    return new TimeRange(start, start.plus(offset));
  }

  /** Gets the number of seconds in this time range. */
  public long getSeconds() {
    return Duration.between(start, end).getSeconds();
  }

  public @Nonnull Duration getDuration() {
    return Duration.between(start, end);
  }
}
