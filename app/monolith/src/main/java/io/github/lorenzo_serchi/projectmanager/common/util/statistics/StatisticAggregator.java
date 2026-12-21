/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.statistics;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.util.Dag;
import io.github.lorenzo_serchi.projectmanager.common.util.statistics.StatisticUpdates.StatisticUpdate;

/**
 * Utility to ensure invariants on dependant statistics are maintained when a given one is changed.
 */
public final class StatisticAggregator<T extends StatisticType<T>> {

  private final Dag<T> dag;

  private StatisticAggregator(@Nonnull Dag<T> dag) {
    this.dag = dag;
  }

  public static <E extends Enum<E> & StatisticType<E>> @Nonnull StatisticAggregator<E> fromType(
      @Nonnull Class<E> enumType) {
    return new StatisticAggregator<>(
        Dag.fromNodes(Arrays.asList(enumType.getEnumConstants()), StatisticType::getContributions));
  }

  // FIXME [performance] this visits the (effectively immutable) DAG and calculates the min limit
  //  every time
  public @Nullable Integer getLimitFor(@Nonnull T statisticType) {
    return dag.visit(statisticType).stream()
        .map(T::getLimit)
        .filter(Objects::nonNull)
        .min(Integer::compareTo)
        .stream()
        .findFirst()
        .orElse(null);
  }

  public @Nonnull StatisticUpdates<T> getUpdatesForTransition(
      @Nonnull T source, @Nonnull T target) {
    return StatisticUpdates.<T>newBuilder()
        .add(doGetUpdatesForChangeOf(source, -1))
        .add(doGetUpdatesForChangeOf(target, 1))
        .build();
  }

  public @Nonnull StatisticUpdates<T> getUpdatesForIncreaseOf(@Nonnull T statisticType) {
    return doGetUpdatesForChangeOf(statisticType, 1);
  }

  public @Nonnull StatisticUpdates<T> getUpdatesForDecreaseOf(@Nonnull T statisticType) {
    return doGetUpdatesForChangeOf(statisticType, -1);
  }

  public @Nonnull StatisticUpdates<T> getUpdatesForDecreaseOf(@Nonnull T statisticType, int delta) {
    return doGetUpdatesForChangeOf(statisticType, -delta);
  }

  private @Nonnull StatisticUpdates<T> doGetUpdatesForChangeOf(
      @Nonnull T statisticType, int delta) {
    return StatisticUpdates.<T>newBuilder()
        .addAll(
            dag.getVisitedCount(statisticType).entrySet().stream()
                .map(e -> new StatisticUpdate<>(e.getKey(), e.getValue() * delta))
                .collect(Collectors.toSet()))
        .build();
  }
}
