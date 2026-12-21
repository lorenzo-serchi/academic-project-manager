/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model;

/** Collects all DB constraint strings. */
public final class DbConstraints {

  public static final String UQ_ASSIGNMENT_PROGRESS_REVIEW_REQUEST_REVIEWED_AT_ASSIGNMENT_ID =
      "uq_assignment_progress_review_request_reviewed_at_assignment_id";
  public static final String UQ_FAQ_QUESTION_SPACE_ID = "uq_faq_question_space_id";
  public static final String UQ_LABEL_NAME_SPACE_ID_TOMBSTONED_AT =
      "uq_label_name_space_id_tombstoned_at";
  public static final String UQ_PROJECT_TITLE_CREATOR_ID = "uq_project_title_creator_id";
  public static final String UQ_RESOURCE_NAME_PARENT_FOLDER_ID =
      "uq_resource_name_parent_folder_id";
  public static final String UQ_SPACE_MEMBER_USER_ID_SPACE_ID = "uq_space_member_user_id_space_id";
  public static final String UQ_SPACE_NAME = "uq_space_name";
  public static final String UQ_SPACE_STATISTIC_SPACE_ID_TYPE = "uq_space_statistic_space_id_type";
  public static final String UQ_TASK_ASSIGNMENT_REQUEST_REVIEWED_AT_TEAM_ID_TASK_ID =
      "uq_task_assignment_request_reviewed_at_team_id_task_id";
  public static final String UQ_TASK_TITLE_SPACE_ID = "uq_task_title_space_id";
  public static final String UQ_TEAM_JOIN_REQUEST_REVIEWED_AT_REQUESTER_ID_TEAM_ID =
      "uq_team_join_request_reviewed_at_requester_id_team_id";
  public static final String UQ_TEAM_MEMBER_SPACE_MEMBER_ID_TEAM_ID =
      "uq_team_member_space_member_id_team_id";
  public static final String UQ_TEAM_VERIFICATION_REQUEST_REVIEWED_AT_TEAM_ID =
      "uq_team_verification_request_reviewed_at_team_id";
  public static final String UQ_TOPIC_LABEL_ASSIGNMENT_TOPIC_ID_LABEL_ID =
      "uq_topic_label_assignment_topic_id_label_id";
  public static final String UQ_TASK_LABEL_ASSIGNMENT_TASK_ID_LABEL_ID =
      "uq_task_label_assignment_task_id_label_id";
  public static final String UQ_FAQ_LABEL_ASSIGNMENT_FAQ_ID_LABEL_ID =
      "uq_faq_label_assignment_faq_id_label_id";
  public static final String UQ_RESOURCE_LABEL_ASSIGNMENT_RESOURCE_ID_LABEL_ID =
      "uq_resource_label_assignment_resource_id_label_id";
  public static final String UQ_ASSIGNMENT_ADVISORY_ASSIGNMENT_ID_ADVISOR_ID =
      "uq_assignment_advisory_assignment_id_advisor_id";
  public static final String UQ_TOPIC_TITLE_ASSIGNMENT_ID = "uq_topic_title_assignment_id";
  public static final String UQ_INBOX_SUBSCRIPTION_INBOX_ID_TYPE =
      "uq_inbox_subscription_inbox_id_type";
  public static final String UQ_INBOX_ENTRY_INBOX_ID_UPDATE_ID =
      "uq_inbox_entry_inbox_id_update_id";
  public static final String UQ_ASSIGNMENT_TEAM_ID = "uq_assignment_team_id";
  public static final String UQ_ASSIGNMENT_TASK_ID = "uq_assignment_task_id";

  private DbConstraints() {
    // This utility class should not be instantiated
  }
}
