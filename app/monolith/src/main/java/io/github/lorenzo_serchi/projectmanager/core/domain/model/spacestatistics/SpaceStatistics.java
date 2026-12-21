/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics;

import static java.util.stream.Collectors.toMap;

import jakarta.annotation.Nonnull;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public final class SpaceStatistics {

  private final Map<SpaceStatisticType, SpaceStatistic> spaceStatisticMap;

  private SpaceStatistics(@Nonnull Map<SpaceStatisticType, SpaceStatistic> spaceStatisticMap) {
    this.spaceStatisticMap = Map.copyOf(spaceStatisticMap);
  }

  public static @Nonnull SpaceStatistics of(
      @Nonnull Map<SpaceStatisticType, SpaceStatistic> spaceStatisticMap) {
    return new SpaceStatistics(spaceStatisticMap);
  }

  public static @Nonnull SpaceStatistics of(@Nonnull Set<SpaceStatistic> spaceStatistics) {
    return new SpaceStatistics(
        spaceStatistics.stream().collect(toMap(SpaceStatistic::getKey, s -> s)));
  }

  /**
   * Returns the count for the space statistic of the given {@code type}.
   *
   * @throws IllegalStateException if the space statistic is not present.
   */
  public int getCount(@Nonnull SpaceStatisticType type) {
    final SpaceStatistic spaceStat = spaceStatisticMap.get(type);
    if (spaceStat == null) {
      throw new IllegalStateException("Space statistic of type " + type + " not present.");
    }
    return spaceStat.getCount();
  }

  /**
   * Returns the count for the space statistic of the given {@code type} from the statistics already
   * present, or from the {@code statSupplier} if it is not present.
   */
  public int getCountOrElse(
      @Nonnull SpaceStatisticType type, @Nonnull Supplier<SpaceStatistic> statSupplier) {
    return spaceStatisticMap.get(type) != null
        ? spaceStatisticMap.get(type).getCount()
        : statSupplier.get().getCount();
  }
}
