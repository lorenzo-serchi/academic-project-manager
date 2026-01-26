/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.messaging;

/**
 * Application-wide constants keeping track of how messaging topics are called for each aggregate.
 */
// FIXME: hardcoded. Configure dynamically.
public class Aggregates {

  public static final String USER = "User";
  public static final String SPACE = "Space";
  public static final String SPACE_MEMBER = "SpaceMember";
  public static final String ASSIGNMENT = "Assignment";
  public static final String TASK = "Task";
  public static final String TEAM = "Team";
  public static final String TOPIC = "Topic";
  public static final String REQUEST = "Request";
  public static final String ASSIGNMENT_PROGRESS_REVIEW = "AssignmentProgressReview";
  public static final String ANNOUNCEMENT = "Announcement";

  private Aggregates() {}
}
