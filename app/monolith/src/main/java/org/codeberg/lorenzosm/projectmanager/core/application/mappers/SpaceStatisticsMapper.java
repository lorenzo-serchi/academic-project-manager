/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.out.stats.SpaceAssignmentsStatisticsDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.out.stats.SpaceFaqsStatisticsDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.out.stats.SpaceStatisticsDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.out.stats.SpaceTasksStatisticsDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.out.stats.SpaceTeamsStatisticsDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType.SpaceStatisticCategory;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatistics;

@ApplicationScoped
public class SpaceStatisticsMapper {

  public @Nonnull SpaceStatisticsDto toAppDto(
      @Nonnull SpaceStatistics stats, @Nonnull Set<SpaceStatisticCategory> categoriesToInclude) {
    final var spaceStatsDto = SpaceStatisticsDto.newBuilder();
    for (SpaceStatisticCategory categoryToInclude : categoriesToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (categoryToInclude) {
            case ANNOUNCEMENT ->
                spaceStatsDto.announcements(stats.getCount(SpaceStatisticType.ANNOUNCEMENTS));
            case MEMBER -> spaceStatsDto.members(stats.getCount(SpaceStatisticType.MEMBERS));
            case FAQ ->
                spaceStatsDto.faqs(
                    SpaceFaqsStatisticsDto.newBuilder()
                        .drafted(stats.getCount(SpaceStatisticType.DRAFTED_FAQS))
                        .notDrafted(stats.getCount(SpaceStatisticType.NOT_DRAFTED_FAQS))
                        .total(stats.getCount(SpaceStatisticType.TOTAL_FAQS))
                        .build());
            case LABEL -> spaceStatsDto.labels(stats.getCount(SpaceStatisticType.LABELS));
            case TASK ->
                spaceStatsDto.tasks(
                    SpaceTasksStatisticsDto.newBuilder()
                        .drafted(stats.getCount(SpaceStatisticType.DRAFTED_TASKS))
                        .available(stats.getCount(SpaceStatisticType.AVAILABLE_TASKS))
                        .requested(stats.getCount(SpaceStatisticType.REQUESTED_TASKS))
                        .assigned(stats.getCount(SpaceStatisticType.ASSIGNED_TASKS))
                        .total(stats.getCount(SpaceStatisticType.TOTAL_TASKS))
                        .build());
            case TEAM ->
                spaceStatsDto.teams(
                    SpaceTeamsStatisticsDto.newBuilder()
                        .unverified(stats.getCount(SpaceStatisticType.UNVERIFIED_TEAMS))
                        .verified(stats.getCount(SpaceStatisticType.VERIFIED_TEAMS))
                        .active(stats.getCount(SpaceStatisticType.ACTIVE_TEAMS))
                        .retired(stats.getCount(SpaceStatisticType.RETIRED_TEAMS))
                        .total(stats.getCount(SpaceStatisticType.TOTAL_TASKS))
                        .build());
            case ASSIGNMENT ->
                spaceStatsDto.assignments(
                    SpaceAssignmentsStatisticsDto.newBuilder()
                        .active(stats.getCount(SpaceStatisticType.ACTIVE_ASSIGNMENTS))
                        .archived(stats.getCount(SpaceStatisticType.ARCHIVED_ASSIGNMENTS))
                        .published(stats.getCount(SpaceStatisticType.PUBLISHED_ASSIGNMENTS))
                        .total(stats.getCount(SpaceStatisticType.TOTAL_ASSIGNMENTS))
                        .build());
          };
    }
    return spaceStatsDto.build();
  }
}
