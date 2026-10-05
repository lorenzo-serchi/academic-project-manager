package org.codeberg.lorenzosm.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import org.apache.commons.statistics.distribution.BinomialDistribution;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.distributions.TimeDistribution;

public class BinomialPointProcess {

  private final TimeRange timeWindow;
  private final int count;
  private final TimeDistribution uniformDistribution;

  private BinomialPointProcess(
      int maxPoints,
      double inclusionProbability,
      @Nonnull TimeRange timeWindow,
      @Nonnull org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext ctx) {
    this.timeWindow = Objects.requireNonNull(timeWindow);
    this.count = ctx.sampleFrom(BinomialDistribution.of(maxPoints, inclusionProbability));
    this.uniformDistribution =
        TimeDistribution.ofUniform(Duration.between(timeWindow.start(), timeWindow.end()), ctx);
  }

  public static @Nonnull BinomialPointProcess of(
      int maxPoints, double inclusionProbability, @Nonnull TimeRange timeWindow) {
    return new BinomialPointProcess(
        maxPoints,
        inclusionProbability,
        timeWindow,
        org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext.ofDefault());
  }

  /**
   * Creates a {@code BinomialPointProcess} configured to create at most {@code maxPoints} with
   * average set to {@code averagePoints} in the specified {@code timeWindow}.
   *
   * <p>If {@code averagePoints} exceeds {@code maxPoints}, then the former is set to equal the
   * latter.
   */
  public static @Nonnull BinomialPointProcess fromAverage(
      int maxPoints, int averagePoints, @Nonnull TimeRange timeWindow) {
    if (averagePoints > maxPoints) {
      averagePoints = maxPoints;
    }
    return new BinomialPointProcess(
        maxPoints, (double) averagePoints / maxPoints, timeWindow, GenerationContext.ofDefault());
  }

  public <T> @Nonnull Stream<T> mapInstants(@Nonnull Function<Instant, T> mapper) {
    return uniformDistribution.sampleInstants(timeWindow.start(), count).map(mapper);
  }

  public @Nonnull Stream<Instant> sampleInstants() {
    return uniformDistribution.sampleInstants(timeWindow.start(), count);
  }
}
