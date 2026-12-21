/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.stream.Stream;
import org.apache.commons.statistics.distribution.ContinuousDistribution;
import org.apache.commons.statistics.distribution.ExponentialDistribution;
import org.apache.commons.statistics.distribution.NormalDistribution;
import org.apache.commons.statistics.distribution.UniformContinuousDistribution;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.Rate;

public final class TimeDistribution {

  private final ContinuousDistribution distribution;
  private final GenerationContext ctx;

  private TimeDistribution(
      @Nonnull ContinuousDistribution distribution, @Nullable GenerationContext ctx) {
    this.distribution = Objects.requireNonNull(distribution);
    this.ctx = ctx != null ? ctx : GenerationContext.ofDefault();
  }

  public static @Nonnull TimeDistribution ofUniform(@Nonnull Duration duration) {
    return new TimeDistribution(UniformContinuousDistribution.of(0, toDouble(duration)), null);
  }

  public static @Nonnull TimeDistribution ofUniform(
      @Nonnull Duration duration, @Nonnull GenerationContext ctx) {
    return new TimeDistribution(UniformContinuousDistribution.of(0, toDouble(duration)), ctx);
  }

  public static @Nonnull TimeDistribution ofExponential(@Nonnull Rate rate) {
    return new TimeDistribution(ExponentialDistribution.of(1 / rate.getRateInSeconds()), null);
  }

  public static @Nonnull TimeDistribution ofNormal(@Nonnull Duration mean, @Nonnull Duration sd) {
    return new TimeDistribution(NormalDistribution.of(toDouble(mean), toDouble(sd)), null);
  }

  private static double toDouble(@Nonnull Duration duration) {
    return duration.getSeconds();
  }

  private @Nonnull Instant toInstant(@Nonnull Instant offset, double sample) {
    return offset.plus(toDuration(sample));
  }

  public double survivalProbability(@Nonnull Duration duration) {
    return distribution.survivalProbability(toDouble(duration));
  }

  private @Nonnull Duration toDuration(double sample) {
    return Duration.ofSeconds((long) Math.floor(sample));
  }

  public @Nonnull Duration sample() {
    return toDuration(ctx.sampleFrom(distribution));
  }

  public @Nonnull Instant sampleInstant(@Nonnull Instant offset) {
    return offset.plus(toDuration(ctx.sampleFrom(distribution)));
  }

  public @Nonnull Stream<Instant> sampleInstants(@Nonnull Instant offset, int sampleSize) {
    return ctx.sampleFrom(distribution, sampleSize).mapToObj(this::toDuration).map(offset::plus);
  }

  public @Nonnull Stream<Duration> sample(int sampleSize) {
    return ctx.sampleFrom(distribution, sampleSize).mapToObj(this::toDuration);
  }
}
