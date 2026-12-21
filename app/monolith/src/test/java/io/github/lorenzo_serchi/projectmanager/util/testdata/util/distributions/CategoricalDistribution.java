/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import io.github.lorenzo_serchi.projectmanager.common.util.Pair;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;

// Inspired by org.apache.commons.math3.distribution.EnumeratedDistribution<T>
// from the Apache Commons Math project (org.apache.commons:commons.math3:3.6.1).
// I could not find a similar distribution in the sister project's 'Apache Commons Statistics'
// module for distributions (org.apache.commons:commons.statistics.distribution).
/**
 * An implementation of a <a
 * href="https://en.wikipedia.org/wiki/Categorical_distribution">categorical distribution
 * (Wikipedia)</a>.
 */
public final class CategoricalDistribution<K> {

  private final List<K> categories;
  private final double[] probabilities;
  private final double[] cumulativeProbabilities;
  private final GenerationContext ctx;

  private CategoricalDistribution(
      @Nonnull List<Pair<K, Double>> pmf, @Nullable GenerationContext ctx) {
    this.categories = new ArrayList<>(pmf.size());
    final double[] probs = new double[pmf.size()];
    for (int i = 0; i < pmf.size(); i++) {
      final Pair<K, Double> sample = pmf.get(i);
      categories.add(sample.left());
      final double p = sample.right();
      if (p < 0) {
        throw new IllegalArgumentException("Probability cannot be negative.");
      }
      probs[i] = sample.right();
    }
    this.probabilities = normalize(probs);
    this.cumulativeProbabilities = new double[probabilities.length];
    double sum = 0;
    for (int i = 0; i < probabilities.length; i++) {
      sum += probabilities[i];
      cumulativeProbabilities[i] = sum;
    }
    this.ctx = ctx != null ? ctx : GenerationContext.ofDefault();
  }

  public static <T> @Nonnull CategoricalDistribution<T> of(@Nonnull List<Pair<T, Double>> pmf) {
    return new CategoricalDistribution<>(pmf, null);
  }

  public static <T> @Nonnull CategoricalDistribution<T> of(
      @Nonnull List<Pair<T, Double>> pmf, @Nonnull GenerationContext ctx) {
    return new CategoricalDistribution<>(pmf, Objects.requireNonNull(ctx));
  }

  public double probability(@Nonnull K k) {
    double probability = 0;
    for (int i = 0; i < categories.size(); i++) {
      if (categories.get(i).equals(k)) {
        probability += probabilities[i];
      }
    }
    return probability;
  }

  public @Nonnull K sample() {
    return doSample(this.ctx);
  }

  public @Nonnull K sample(@Nonnull GenerationContext ctx) {
    return doSample(ctx);
  }

  private @Nonnull K doSample(@Nonnull GenerationContext ctx) {
    final double randomValue = ctx.rng().nextDouble();
    int index = Arrays.binarySearch(cumulativeProbabilities, randomValue);
    if (index < 0) {
      index = -index - 1;
    }
    return randomValue < cumulativeProbabilities[index]
        ? categories.get(index)
        : categories.getLast();
  }

  /** Get an infinite stream of samples. */
  public @Nonnull Stream<K> samples() {
    return Stream.generate(this::sample);
  }

  /** Get stream of {@code sampleCount} samples. */
  public @Nonnull Stream<K> samples(int sampleCount) {
    return Stream.generate(this::sample).limit(sampleCount);
  }

  private @Nonnull double[] normalize(@Nonnull double[] probabilities) {
    double sum = 0;
    for (double probability : probabilities) {
      sum += probability;
    }
    if (sum == 0) {
      throw new IllegalArgumentException("Probabilities sum to zero.");
    }
    final double[] out = new double[probabilities.length];
    for (int i = 0; i < probabilities.length; i++) {
      out[i] = probabilities[i] / sum;
    }
    return out;
  }
}
