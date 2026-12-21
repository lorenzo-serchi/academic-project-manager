/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

  public static @Nonnull TimeRange ofBefore(@Nonnull Instant end) {
    return new TimeRange(FakeInstant.MIN, end);
  }

  public static @Nonnull TimeRange ofAfterOrAt(@Nonnull Instant... instants) {
    final Instant latest = Arrays.stream(instants).max(Instant::compareTo).orElseThrow();
    return new TimeRange(latest, FakeInstant.PAST);
  }

  public static @Nonnull TimeRange of(@Nonnull Instant start, @Nonnull Duration offset) {
    return TimeRange.of(start, start.plus(offset));
  }

  public static @Nonnull List<TimeRange> splitInto(@Nonnull TimeRange timeRange, int partsCount) {
    final Duration totalDuration = timeRange.getDuration();
    final Duration partDuration = totalDuration.dividedBy(partsCount);
    final List<TimeRange> result = new ArrayList<>(partsCount);
    Instant startTime = timeRange.start;
    for (int i = 0; i < partsCount; i++) {
      final TimeRange part = TimeRange.of(startTime, partDuration);
      result.add(part);
      startTime = part.end;
    }
    final Duration leftoverDuration = totalDuration.minus(partDuration.multipliedBy(partsCount));
    if (!leftoverDuration.isZero()) {
      final TimeRange lastPart = result.removeLast();
      result.add(TimeRange.of(lastPart.start, lastPart.end.plus(leftoverDuration)));
    }
    return result;
  }

  /** Gets the number of seconds in this time range. */
  public long getSeconds() {
    return Duration.between(start, end).getSeconds();
  }

  public @Nonnull Duration getDuration() {
    return Duration.between(start, end);
  }
}
