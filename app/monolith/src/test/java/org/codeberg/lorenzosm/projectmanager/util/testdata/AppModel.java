/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata;

import jakarta.annotation.Nonnull;
import java.time.Duration;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.FakeInstant;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.TimeRange;

public final class AppModel {

  private static final Instant APP_EPOCH = FakeInstant.MIN;
  private static final Duration CREATION_DURATION = Duration.ofDays(1);

  // ordered time ranges to simplify seeding and ensure causality
  private static final TimeRange DEFAULT_USER_CREATION_RANGE =
      TimeRange.of(APP_EPOCH, CREATION_DURATION);

  private static final TimeRange DEFAULT_SPACE_CREATION_RANGE =
      TimeRange.of(DEFAULT_USER_CREATION_RANGE.end(), CREATION_DURATION);

  private static final TimeRange DEFAULT_SPACE_MEMBER_CREATION_RANGE =
      TimeRange.of(DEFAULT_SPACE_CREATION_RANGE.end(), CREATION_DURATION);

  private static final TimeRange DEFAULT_TASK_CREATION_RANGE =
      TimeRange.of(DEFAULT_SPACE_MEMBER_CREATION_RANGE.end(), CREATION_DURATION);

  private static final TimeRange DEFAULT_TEAM_CREATION_RANGE =
      TimeRange.of(DEFAULT_TASK_CREATION_RANGE.end(), CREATION_DURATION);

  private static final TimeRange DEFAULT_TEAM_VERIFICATION_RANGE =
      TimeRange.of(DEFAULT_TEAM_CREATION_RANGE.end(), CREATION_DURATION);

  private static final TimeRange DEFAULT_ASSIGNMENT_CREATION_RANGE =
      TimeRange.of(DEFAULT_TEAM_VERIFICATION_RANGE.end(), CREATION_DURATION);

  private AppModel() {
    // This utility class should not be instantiated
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

  public static @Nonnull TimeRange getDefaultTeamVerificationRange() {
    return DEFAULT_TEAM_VERIFICATION_RANGE;
  }

  public static @Nonnull TimeRange getDefaultAssignmentCreationRange() {
    return DEFAULT_ASSIGNMENT_CREATION_RANGE;
  }
}
