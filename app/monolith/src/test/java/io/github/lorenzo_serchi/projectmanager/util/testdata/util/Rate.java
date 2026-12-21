/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class Rate {

  private final double value;
  private final ChronoUnit timeUnit;

  public Rate(double value, @Nonnull ChronoUnit timeUnit) {
    this.value = value;
    this.timeUnit = Objects.requireNonNull(timeUnit);
  }

  public static @Nonnull Rate of(double value, @Nonnull ChronoUnit timeUnit) {
    return new Rate(value, timeUnit);
  }

  public static @Nonnull Rate of(double count, @Nonnull Duration timeWindow) {
    return new Rate(count / timeWindow.getSeconds(), ChronoUnit.SECONDS);
  }

  public static @Nonnull Rate of(double count, @Nonnull TimeRange timeWindow) {
    return new Rate(count / timeWindow.getSeconds(), ChronoUnit.SECONDS);
  }

  public static @Nonnull Rate ofSeconds(double value) {
    return new Rate(value, ChronoUnit.SECONDS);
  }

  public double getRateInSeconds() {
    return value / timeUnit.getDuration().getSeconds();
  }
}
