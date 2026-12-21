/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics;

import static java.util.Collections.emptySet;
import static java.util.stream.Collectors.groupingBy;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Arrays;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.util.statistics.StatisticType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;

// FIXME [bug] implement updates along write paths. Use CDI @Observes alongside existing event
//  publishers (to ensure they are performed in same transaction instead of through Kafka).
public enum SpaceStatisticType implements StatisticType<SpaceStatisticType> {
  ANNOUNCEMENTS(SpaceStatisticCategory.ANNOUNCEMENT, Space.MAX_ANNOUNCEMENTS),
  LABELS(SpaceStatisticCategory.LABEL, Space.MAX_LABELS),
  MEMBERS(SpaceStatisticCategory.MEMBER, Space.MAX_SPACE_MEMBERS),
  // FAQs
  TOTAL_FAQS(SpaceStatisticCategory.FAQ, Space.MAX_FAQS),
  NOT_DRAFTED_FAQS(SpaceStatisticCategory.FAQ, contributesTo(TOTAL_FAQS)),
  DRAFTED_FAQS(SpaceStatisticCategory.FAQ, contributesTo(TOTAL_FAQS)),
  // tasks
  TOTAL_TASKS(SpaceStatisticCategory.TASK, Space.MAX_TASKS),
  DRAFTED_TASKS(SpaceStatisticCategory.TASK, contributesTo(TOTAL_TASKS)),
  AVAILABLE_TASKS(SpaceStatisticCategory.TASK, contributesTo(TOTAL_TASKS)),
  REQUESTED_TASKS(SpaceStatisticCategory.TASK, contributesTo(AVAILABLE_TASKS)),
  ASSIGNED_TASKS(SpaceStatisticCategory.TASK, contributesTo(TOTAL_TASKS)),
  // teams
  TOTAL_TEAMS(SpaceStatisticCategory.TEAM, Space.MAX_TEAMS),
  UNVERIFIED_TEAMS(SpaceStatisticCategory.TEAM, contributesTo(TOTAL_TEAMS)),
  VERIFIED_TEAMS(SpaceStatisticCategory.TEAM, contributesTo(TOTAL_TEAMS)),
  ACTIVE_TEAMS(SpaceStatisticCategory.TEAM, contributesTo(VERIFIED_TEAMS)),
  RETIRED_TEAMS(SpaceStatisticCategory.TEAM, contributesTo(VERIFIED_TEAMS)),
  // assignments
  TOTAL_ASSIGNMENTS(SpaceStatisticCategory.ASSIGNMENT, Space.MAX_ASSIGNMENTS),
  ACTIVE_ASSIGNMENTS(SpaceStatisticCategory.ASSIGNMENT, contributesTo(TOTAL_ASSIGNMENTS)),
  ARCHIVED_ASSIGNMENTS(SpaceStatisticCategory.ASSIGNMENT, contributesTo(TOTAL_ASSIGNMENTS)),
  PUBLISHED_ASSIGNMENTS(SpaceStatisticCategory.ASSIGNMENT, contributesTo(ARCHIVED_ASSIGNMENTS));

  public static final BiDomainAssertion<Space, SpaceStatisticType> statisticIncrease =
      (space, statisticType, runner) -> {
        final Integer statisticLimit = statisticType.getLimit();
        if (statisticLimit != null && space.getStatCount(statisticType) > statisticLimit) {
          runner.addException(
              SpaceException.ofStatisticLimitReached(statisticType, statisticLimit));
        }
      };
  private static final Map<SpaceStatisticCategory, Set<SpaceStatisticType>> BY_CATEGORY =
      Arrays.stream(values()).collect(groupingBy(t -> t.category, Collectors.toSet()));
  private final SpaceStatisticCategory category;
  private final Set<SpaceStatisticType> contributions;
  private final Integer limit;

  SpaceStatisticType(@Nonnull SpaceStatisticCategory category, int limit) {
    this.category = category;
    this.contributions = emptySet();
    this.limit = limit;
  }

  SpaceStatisticType(
      @Nonnull SpaceStatisticCategory category, @Nonnull Set<SpaceStatisticType> contributions) {
    this.category = category;
    this.contributions = Set.copyOf(contributions);
    this.limit = null;
  }

  public static @Nonnull Set<SpaceStatisticType> getTypesForCategory(
      @Nonnull SpaceStatisticCategory category) {
    return BY_CATEGORY.get(category);
  }

  private static @Nonnull Set<SpaceStatisticType> contributesToNothing() {
    return emptySet();
  }

  private static @Nonnull Set<SpaceStatisticType> contributesTo(
      @Nonnull SpaceStatisticType... types) {
    return Arrays.stream(types).collect(Collectors.toSet());
  }

  @Override
  public @Nonnull Set<SpaceStatisticType> getContributions() {
    return contributions;
  }

  @Override
  public @Nullable Integer getLimit() {
    return limit;
  }

  @Override
  public int getLimitNonNull() {
    if (limit == null) {
      throw new NoSuchElementException("Limit not set");
    }
    return limit;
  }

  public enum SpaceStatisticCategory {
    ANNOUNCEMENT,
    MEMBER,
    FAQ,
    LABEL,
    TASK,
    TEAM,
    ASSIGNMENT
  }
}
