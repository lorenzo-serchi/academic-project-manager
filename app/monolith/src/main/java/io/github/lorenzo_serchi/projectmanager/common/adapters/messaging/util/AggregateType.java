/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util;

/**
 * Application-wide constants keeping track of how messaging topics are called for each aggregate.
 */
// FIXME [maintainability] hardcoded. Configure dynamically.
public class AggregateType {

  public static final String ANNOUNCEMENT = "Announcement";
  public static final String ASSIGNMENT = "Assignment";
  public static final String ASSIGNMENT_PROGRESS_REVIEW = "AssignmentProgressReview";
  public static final String FAQ = "Faq";
  public static final String LABEL = "Label";
  public static final String REQUEST = "Request";
  public static final String RESOURCE = "Resource";
  public static final String RESOURCE_COMMENT = "ResourceComment";
  public static final String SPACE = "Space";
  public static final String SPACE_MEMBER = "SpaceMember";
  public static final String TASK = "Task";
  public static final String TEAM = "Team";
  public static final String TEAM_MEMBER = "TeamMember";
  public static final String TOPIC = "Topic";
  public static final String TOPIC_MESSAGE = "TopicMessage";
  public static final String USER = "User";

  private AggregateType() {
    // This utility class should not be instantiated
  }
}
