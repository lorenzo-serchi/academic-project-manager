/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.stream.Stream;

public final class InstantUtils {

  private InstantUtils() {}

  public static Instant biasedBefore(@Nonnull Instant... instants) {
    final Instant earliest = Stream.of(instants)
        .min(Instant::compareTo)
        .orElseThrow();

    return FakerFactory.fromInstancio()
        .options()
        .option(randomBefore(instants), earliest);
  }

  /**
   * Generates an instant that is after the given ones, with ~50% probability of returning exactly
   * the latest.
   *
   * <p>This is useful for tests that are equally critical to equality and inequality of the
   * latest of multiple instants.
   */
  public static Instant biasedAfterOrAt(@Nonnull Instant... instants) {
    final Instant latest = Stream.of(instants)
        .max(Instant::compareTo)
        .orElseThrow();

    return FakerFactory.fromInstancio()
        .options()
        .option(randomAfterOrAt(instants), latest);
  }

  /** Generates a random instant that is after all the given ones (or exactly equal to the latest). */
  public static Instant randomAfterOrAt(@Nonnull Instant... instants) {
    final Instant latest = Stream.of(instants)
        .max(Instant::compareTo)
        .orElseThrow();
    return FakerFactory.fromInstancio()
        .timeAndDate()
        .between(latest, Instant.now());
  }

  /** Generates a random instant that is (strictly) before all the given ones. */
  public static Instant randomBefore(@Nonnull Instant... instants) {
    final Instant earliest = Stream.of(instants)
        .max(Instant::compareTo)
        .orElseThrow();
    return FakerFactory.fromInstancio()
        .timeAndDate()
        .between(Instant.EPOCH, earliest);

  }

  /** Generates a random instant between two given ones. Inclusive of {@code first}. */
  public static Instant randomBetween(@Nonnull Instant first, @Nonnull Instant second) {
    final Instant earliest = first.isBefore(second) ? first : second;
    final Instant latest = first.isAfter(second) ? first : second;
    return FakerFactory.fromInstancio()
        .timeAndDate()
        .between(earliest, latest);
  }
}
