/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata;

import jakarta.annotation.Nonnull;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

public final class AppModel {

  private static final TimeRange APP_TIMERANGE =
      TimeRange.of(FakeInstant.MIN, Duration.of(1000, ChronoUnit.DAYS));

  // ordered time ranges to simplify seeding and ensure causality
  private static final TimeRange DEFAULT_USER_CREATION_RANGE;
  private static final TimeRange DEFAULT_SPACE_CREATION_RANGE;
  private static final TimeRange DEFAULT_SPACE_MEMBER_CREATION_RANGE;
  private static final TimeRange DEFAULT_TASK_CREATION_RANGE;
  private static final TimeRange DEFAULT_TEAM_CREATION_RANGE;
  private static final TimeRange DEFAULT_ASSIGNMENT_CREATION_RANGE;
  private static final TimeRange DEFAULT_RESOURCE_CREATION_RANGE;
  private static final TimeRange DEFAULT_TOPIC_CREATION_RANGE;

  static {
    final List<TimeRange> timeRanges = TimeRange.splitInto(APP_TIMERANGE, 7);
    DEFAULT_USER_CREATION_RANGE = timeRanges.getFirst();
    DEFAULT_SPACE_CREATION_RANGE = timeRanges.get(1);
    DEFAULT_SPACE_MEMBER_CREATION_RANGE = timeRanges.get(2);
    DEFAULT_TASK_CREATION_RANGE = timeRanges.get(3);
    DEFAULT_TEAM_CREATION_RANGE = timeRanges.get(4);
    DEFAULT_RESOURCE_CREATION_RANGE = timeRanges.get(5);
    DEFAULT_TOPIC_CREATION_RANGE = timeRanges.get(5);
    DEFAULT_ASSIGNMENT_CREATION_RANGE = timeRanges.getLast();
  }

  private AppModel() {
    // This utility class should not be instantiated
  }

  public static @Nonnull TimeRange getDefaultAppRange() {
    return APP_TIMERANGE;
  }

  public static @Nonnull TimeRange getDefaultUserCreationRange() {
    return DEFAULT_USER_CREATION_RANGE;
  }

  public static @Nonnull TimeRange getDefaultSpaceCreationRange() {
    return DEFAULT_SPACE_CREATION_RANGE;
  }

  public static @Nonnull TimeRange getDefaultSpaceMemberCreationRange() {
    return DEFAULT_SPACE_MEMBER_CREATION_RANGE;
  }

  public static @Nonnull TimeRange getDefaultTaskCreationRange() {
    return DEFAULT_TASK_CREATION_RANGE;
  }

  public static @Nonnull TimeRange getDefaultTeamCreationRange() {
    return DEFAULT_TEAM_CREATION_RANGE;
  }

  public static @Nonnull TimeRange getDefaultAssignmentCreationRange() {
    return DEFAULT_ASSIGNMENT_CREATION_RANGE;
  }

  public static @Nonnull TimeRange getDefaultResourceCreationRange() {
    return DEFAULT_RESOURCE_CREATION_RANGE;
  }

  public static @Nonnull TimeRange getDefaultTopicCreationRange() {
    return DEFAULT_TOPIC_CREATION_RANGE;
  }
}
