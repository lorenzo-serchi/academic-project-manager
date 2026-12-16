/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.util;

import java.time.Instant;

/**
 * Allows for tests to be independent of the system-clock.
 *
 * <p>All tests should act in the range:
 *
 * <pre>
 *     [{@link #MIN},{@link #PAST}] or [{@link #FUTURE},{@link #MAX}]
 * </pre>
 *
 * by doing so they are guaranteed stable results independent of the system clock.
 */
public final class FakeInstant {

  /** An instant guaranteed to be in the past before {@link FakeInstant#PAST} */
  public static final Instant MIN = Instant.parse("1925-01-01T00:00:00Z");

  /**
   * An instant guaranteed to be in the past.
   *
   * <p>This can be used alongside {@link FakeInstant#MIN} to create a random instant in the past.
   */
  public static final Instant PAST = Instant.parse("2025-01-01T00:00:00Z");

  /**
   * An arbitrary instant that represents the current time (between {@link FakeInstant#PAST} and
   * {@link FakeInstant#FUTURE}).
   */
  public static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

  /**
   * An instant guaranteed to be in the future.
   *
   * <p>This can be used alongside {@link FakeInstant#MAX} to create a random instant in the future.
   */
  public static final Instant FUTURE = Instant.parse("2125-01-01T00:00:00Z");

  /** An instant guaranteed to be in the future after {@link FakeInstant#FUTURE} */
  public static final Instant MAX = Instant.parse("2225-01-01T00:00:00Z");
}
