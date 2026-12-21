/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.stream.Stream;

public final class InstantUtils {

  private InstantUtils() {
    // This utility class should not be instantiated
  }

  /**
   * Generates a random instant that is after all the given ones, yet still before {@link
   * FakeInstant#PAST}.
   *
   * @throws IllegalArgumentException if the resulting instant is outside the [{@link
   *     FakeInstant#MIN}, {@link FakeInstant#PAST}] range.
   * @see FakeInstant
   */
  public static @Nonnull Instant randomAfterInPast(@Nonnull Instant... instants) {
    final Instant latest = Stream.of(instants).max(Instant::compareTo).orElseThrow();
    return randomBetween(latest, FakeInstant.PAST);
  }

  /**
   * Generates a random instant that is after all the given ones, up to {@link FakeInstant#MAX}.
   *
   * @throws IllegalArgumentException if the resulting instant is outside the valid FakeInstant
   *     range.
   * @see FakeInstant
   */
  public static @Nonnull Instant randomAfter(@Nonnull Instant... instants) {
    final Instant latest = Stream.of(instants).max(Instant::compareTo).orElseThrow();
    return randomBetween(latest, FakeInstant.MAX);
  }

  /**
   * Generates a random instant that is before all the given ones, up to {@link FakeInstant#MIN}
   *
   * @throws IllegalArgumentException if the resulting instant is outside the valid FakeInstant
   *     range.
   * @see FakeInstant
   */
  public static @Nonnull Instant randomBefore(@Nonnull Instant... instants) {
    final Instant earliest = Stream.of(instants).min(Instant::compareTo).orElseThrow();
    return randomBetween(FakeInstant.MIN, earliest);
  }

  /** Generates a random instant that is guaranteed to be in the past. */
  public static @Nonnull Instant randomInPast() {
    return randomBetween(FakeInstant.MIN, FakeInstant.PAST);
  }

  /**
   * Generates a random instant that is before all the given ones, yet still after {@link
   * FakeInstant#FUTURE}.
   *
   * @throws IllegalArgumentException if the resulting instant is outside the [{@link
   *     FakeInstant#FUTURE}, {@link FakeInstant#MAX}] range.
   * @see FakeInstant
   */
  public static @Nonnull Instant randomBeforeInFuture(@Nonnull Instant... instants) {
    final Instant earliest = Stream.of(instants).max(Instant::compareTo).orElseThrow();
    return randomBetween(FakeInstant.FUTURE, earliest);
  }

  /**
   * Generates a random instant in the specified {@code timeRange}. Inclusive of {@code start}.
   *
   * @throws IllegalArgumentException if any of the instants, or the resulting instant, is outside
   *     the {@code FakeInstant} range.
   * @see FakeInstant
   */
  public static @Nonnull Instant randomBetween(@Nonnull TimeRange timeRange) {
    return randomBetween(timeRange.start(), timeRange.end());
  }

  /**
   * Generates a random instant between the earliest and latest one. Inclusive of {@code first}.
   *
   * @throws IllegalArgumentException if any of the instants, or the resulting instant, is outside
   *     the {@code FakeInstant} range.
   * @see FakeInstant
   */
  public static @Nonnull Instant randomBetween(@Nonnull Instant first, @Nonnull Instant second) {
    assertInRange(first, second);
    final Instant earliest = first.isBefore(second) ? first : second;
    final Instant latest = first.isAfter(second) ? first : second;
    if ((earliest.isBefore(FakeInstant.PAST) || earliest.equals(FakeInstant.PAST))
        && (latest.isAfter(FakeInstant.FUTURE) || latest.equals(FakeInstant.FUTURE))) {
      throw new IllegalArgumentException(
          "The resulting instant might end up in the unknowable range (after FakeInstant past but "
              + "before FakeInstant future");
    }
    return GenerationContext.ofDefault().faker().timeAndDate().between(earliest, latest);
  }

  private static void assertInRange(@Nonnull Instant... instants) {
    for (Instant instant : instants) {
      if (instant.isBefore(FakeInstant.MIN)) {
        throw new IllegalArgumentException(
            "The instant " + instant + " is before the FakeInstant min");
      }
      if (instant.isAfter(FakeInstant.MAX)) {
        throw new IllegalArgumentException(
            "The instant " + instant + " is after the FakeInstant max");
      }
      if (instant.isAfter(FakeInstant.PAST) && instant.isBefore(FakeInstant.FUTURE)) {
        throw new IllegalArgumentException(
            "The instant "
                + instant
                + " is in the unknowable range (after FakeInstant past but before FakeInstant future)");
      }
    }
  }
}
