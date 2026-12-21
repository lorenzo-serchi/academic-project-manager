/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;
import java.time.Duration;
import java.time.Instant;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import org.apache.commons.statistics.distribution.PoissonDistribution;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.TimeDistribution;

public final class HomogeneousPoissonTimeProcess {

  private final TimeRange timeWindow;
  private final int count;
  private final TimeDistribution uniformDistribution;

  private HomogeneousPoissonTimeProcess(
      @Nonnull Rate rate, @Nonnull TimeRange timeWindow, @Nonnull GenerationContext ctx) {
    this.timeWindow = timeWindow;
    this.count =
        ctx.sampleFrom(PoissonDistribution.of(rate.getRateInSeconds() * timeWindow.getSeconds()));
    this.uniformDistribution =
        TimeDistribution.ofUniform(Duration.between(timeWindow.start(), timeWindow.end()), ctx);
  }

  public static @Nonnull HomogeneousPoissonTimeProcess of(
      @Nonnull Rate rate, @Nonnull TimeRange windowLength, @Nonnull GenerationContext ctx) {
    return new HomogeneousPoissonTimeProcess(rate, windowLength, ctx);
  }

  public static @Nonnull HomogeneousPoissonTimeProcess of(
      @Nonnull Rate rate, @Nonnull TimeRange windowLength) {
    return new HomogeneousPoissonTimeProcess(rate, windowLength, GenerationContext.ofDefault());
  }

  public static @Nonnull HomogeneousPoissonTimeProcess of(
      int averageCount, @Nonnull TimeRange windowLength) {
    return new HomogeneousPoissonTimeProcess(
        Rate.of(averageCount, windowLength), windowLength, GenerationContext.ofDefault());
  }

  public @Nonnull Stream<Instant> sampleInstants() {
    return uniformDistribution.sampleInstants(timeWindow.start(), count);
  }

  public <T> @Nonnull Stream<T> mapInstants(@Nonnull Function<Instant, T> mapper) {
    return uniformDistribution.sampleInstants(timeWindow.start(), count).map(mapper);
  }

  public void forEach(@Nonnull Consumer<Instant> consumer) {
    uniformDistribution.sampleInstants(timeWindow.start(), count).forEach(consumer);
  }
}
