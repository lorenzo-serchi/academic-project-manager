/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.statistics;

import jakarta.annotation.Nonnull;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

public final class StatisticUpdates<T extends StatisticType<T>> {

  final List<StatisticUpdate<T>> updates;

  private StatisticUpdates(@Nonnull Builder<T> builder) {
    updates =
        builder.updates.entrySet().stream()
            .filter(e -> e.getValue() != 0)
            .sorted(Map.Entry.comparingByValue())
            .map(e -> new StatisticUpdate<>(e.getKey(), e.getValue()))
            .toList();
  }

  public static <T extends StatisticType<T>> @Nonnull Builder<T> newBuilder() {
    return new Builder<>();
  }

  public static <T extends StatisticType<T>> @Nonnull StatisticUpdates<T> ofEmpty() {
    return new Builder<T>().build();
  }

  /** Performs the given action on each statistic update, in increasing value of {@code delta}. */
  public void forEach(@Nonnull Consumer<StatisticUpdate<T>> updateConsumer) {
    updates.forEach(updateConsumer);
  }

  public static final class Builder<T extends StatisticType<T>> {

    private final Map<T, Integer> updates = new HashMap<>();

    private Builder() {}

    public Builder<T> add(@Nonnull StatisticUpdate<T> update) {
      this.updates.merge(update.statisticType, update.delta, Integer::sum);
      return this;
    }

    public Builder<T> addAll(@Nonnull Set<StatisticUpdate<T>> updates) {
      for (StatisticUpdate<T> update : updates) {
        this.updates.merge(update.statisticType, update.delta, Integer::sum);
      }
      return this;
    }

    public Builder<T> add(@Nonnull StatisticUpdates<T> wrapper) {
      for (StatisticUpdate<T> update : wrapper.updates) {
        this.updates.merge(update.statisticType, update.delta, Integer::sum);
      }
      return this;
    }

    public @Nonnull StatisticUpdates<T> build() {
      return new StatisticUpdates<>(this);
    }
  }

  public record StatisticUpdate<T>(@Nonnull T statisticType, int delta) {
    public StatisticUpdate {
      Objects.requireNonNull(statisticType);
    }
  }
}
