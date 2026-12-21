/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.errormapping;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;

/**
 * Collects all domain constraints for uniqueness in order to support exhaustive switching.
 *
 * @see HibernateConstraintViolationMapper
 */
public enum UniqueConstraintType {
  ASSIGNMENT_PROGRESS_REVIEW_REQUEST_REVIEWED_AT_ASSIGNMENT_ID(
      DbConstraints.UQ_ASSIGNMENT_PROGRESS_REVIEW_REQUEST_REVIEWED_AT_ASSIGNMENT_ID),
  ASSIGNMENT_TASK_ID(DbConstraints.UQ_ASSIGNMENT_TASK_ID),
  ASSIGNMENT_TEAM_ID(DbConstraints.UQ_ASSIGNMENT_TEAM_ID),
  FAQ_LABEL_ASSIGNMENT_FAQ_ID_LABEL_ID(DbConstraints.UQ_FAQ_LABEL_ASSIGNMENT_FAQ_ID_LABEL_ID),
  FAQ_QUESTION_SPACE_ID(DbConstraints.UQ_FAQ_QUESTION_SPACE_ID),
  INBOX_ENTRY_INBOX_ID_UPDATE_ID(DbConstraints.UQ_INBOX_ENTRY_INBOX_ID_UPDATE_ID),
  INBOX_SUBSCRIPTION_INBOX_ID_TYPE(DbConstraints.UQ_INBOX_SUBSCRIPTION_INBOX_ID_TYPE),
  LABEL_NAME_SPACE_ID_TOMBSTONED_AT(DbConstraints.UQ_LABEL_NAME_SPACE_ID_TOMBSTONED_AT),
  PROJECT_TITLE_CREATOR_ID(DbConstraints.UQ_PROJECT_TITLE_CREATOR_ID),
  RESOURCE_LABEL_ASSIGNMENT_RESOURCE_ID_LABEL_ID(
      DbConstraints.UQ_RESOURCE_LABEL_ASSIGNMENT_RESOURCE_ID_LABEL_ID),
  RESOURCE_NAME_PARENT_FOLDER_ID(DbConstraints.UQ_RESOURCE_NAME_PARENT_FOLDER_ID),
  SPACE_MEMBER_USER_ID_SPACE_ID(DbConstraints.UQ_SPACE_MEMBER_USER_ID_SPACE_ID),
  SPACE_NAME(DbConstraints.UQ_SPACE_NAME),
  SPACE_STATISTIC_SPACE_ID_TYPE(DbConstraints.UQ_SPACE_STATISTIC_SPACE_ID_TYPE),
  TASK_ASSIGNMENT_REQUEST_REVIEWED_AT_TEAM_ID_TASK_ID(
      DbConstraints.UQ_TASK_ASSIGNMENT_REQUEST_REVIEWED_AT_TEAM_ID_TASK_ID),
  TASK_LABEL_ASSIGNMENT_TASK_ID_LABEL_ID(DbConstraints.UQ_TASK_LABEL_ASSIGNMENT_TASK_ID_LABEL_ID),
  TASK_TITLE_SPACE_ID(DbConstraints.UQ_TASK_TITLE_SPACE_ID),
  TEAM_JOIN_REQUEST_REVIEWED_AT_REQUESTER_ID_TEAM_ID(
      DbConstraints.UQ_TEAM_JOIN_REQUEST_REVIEWED_AT_REQUESTER_ID_TEAM_ID),
  TEAM_MEMBER_SPACE_MEMBER_ID_TEAM_ID(DbConstraints.UQ_TEAM_MEMBER_SPACE_MEMBER_ID_TEAM_ID),
  TEAM_VERIFICATION_REQUEST_REVIEWED_AT_TEAM_ID(
      DbConstraints.UQ_TEAM_VERIFICATION_REQUEST_REVIEWED_AT_TEAM_ID),
  TOPIC_LABEL_ASSIGNMENT_TOPIC_ID_LABEL_ID(
      DbConstraints.UQ_TOPIC_LABEL_ASSIGNMENT_TOPIC_ID_LABEL_ID),
  TOPIC_TITLE_ASSIGNMENT_ID(DbConstraints.UQ_TOPIC_TITLE_ASSIGNMENT_ID),
  UQ_ASSIGNMENT_ADVISORY_ASSIGNMENT_ID_ADVISOR_ID(
      DbConstraints.UQ_ASSIGNMENT_ADVISORY_ASSIGNMENT_ID_ADVISOR_ID);
  private final String constraintString;

  UniqueConstraintType(@Nonnull String constraintString) {
    this.constraintString = constraintString;
  }

  public static UniqueConstraintType fromString(@Nonnull String s) {
    return Arrays.stream(values())
        .filter(t -> t.constraintString.equals(s))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unrecognized unique constraint: " + s));
  }
}
