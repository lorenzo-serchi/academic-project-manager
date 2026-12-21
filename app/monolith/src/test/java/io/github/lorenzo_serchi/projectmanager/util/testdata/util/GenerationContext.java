/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.util;

import jakarta.annotation.Nonnull;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import net.datafaker.Faker;
import org.apache.commons.rng.UniformRandomProvider;
import org.apache.commons.rng.simple.RandomSource;
import org.apache.commons.statistics.distribution.ContinuousDistribution;
import org.apache.commons.statistics.distribution.DiscreteDistribution;

/**
 * Utility to support reproducible tests.
 *
 * @see #faker()
 * @see #rng()
 */
public final class GenerationContext {

  // defaults
  private static final long DEFAULT_SEED = 1298523371634319524L;
  private static final ThreadLocal<GenerationContext> DEFAULT_GENERATION_CONTEXT =
      ThreadLocal.withInitial(() -> GenerationContext.withSeed(DEFAULT_SEED));
  private static final Locale DEFAULT_LOCALE = Locale.ENGLISH;

  // overrides
  private final long seed;
  private final UniformRandomProvider rng;
  private final Map<Locale, Faker> fakerByLocale;
  private final Clock clock;

  private GenerationContext(long seed) {
    this.seed = seed;
    this.rng = RandomSource.XO_RO_SHI_RO_128_PP.create(seed);
    this.fakerByLocale = new HashMap<>();
    fakerByLocale.put(DEFAULT_LOCALE, new Faker(DEFAULT_LOCALE, new Random(seed)));
    this.clock = Clock.fixed(FakeInstant.PAST, ZoneOffset.UTC);
  }

  public static @Nonnull GenerationContext ofDefault() {
    return DEFAULT_GENERATION_CONTEXT.get();
  }

  public static void resetDefaultSeed() {
    DEFAULT_GENERATION_CONTEXT.remove();
  }

  public static @Nonnull GenerationContext withSeed(long seed) {
    return new GenerationContext(seed);
  }

  public static boolean flipDefaultCoin() {
    return DEFAULT_GENERATION_CONTEXT.get().rng.nextDouble() < 0.5;
  }

  public static boolean sampleDefaultBernoulli(double probability) {
    return DEFAULT_GENERATION_CONTEXT.get().rng.nextDouble() < probability;
  }

  public boolean sampleBernoulli(double probability) {
    return rng.nextDouble() < probability;
  }

  public int sampleFrom(@Nonnull DiscreteDistribution discreteDistribution) {
    return discreteDistribution.createSampler(rng).sample();
  }

  public @Nonnull IntStream sampleFrom(
      @Nonnull DiscreteDistribution discreteDistribution, int sampleSize) {
    return discreteDistribution.createSampler(rng).samples(sampleSize);
  }

  public double sampleFrom(@Nonnull ContinuousDistribution continuousDistribution) {
    return continuousDistribution.createSampler(rng).sample();
  }

  public @Nonnull DoubleStream sampleFrom(
      @Nonnull ContinuousDistribution continuousDistribution, int sampleSize) {
    return continuousDistribution.createSampler(rng).samples(sampleSize);
  }

  public long seed() {
    return seed;
  }

  public @Nonnull UniformRandomProvider rng() {
    return rng;
  }

  public @Nonnull Faker faker() {
    return fakerByLocale.get(DEFAULT_LOCALE);
  }

  public @Nonnull Faker faker(@Nonnull Locale locale) {
    return fakerByLocale.computeIfAbsent(locale, l -> new Faker(locale));
  }

  public @Nonnull Clock clock() {
    return clock;
  }
}
