/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto;

import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.annotation.Nonnull;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import java.util.Objects;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ProblemType", description = "Type of problems exposed by the app.")
public enum ProblemTypeDto {
  // generic
  NOT_FOUND("not-found"),
  CONFLICT("conflict"),
  BAD_REQUEST("bad-request"),
  FORBIDDEN("forbidden"),
  INTERNAL_ERROR("internal"),
  UNAUTHORIZED("unauthorized"),
  // announcements
  ANNOUNCEMENT_NOT_FOUND("announcement/not-found"),
  // assignments
  ASSIGNMENT_NOT_FOUND("assignment/not-found"),
  ASSIGNMENT_ALREADY_PUBLISHED("assignment/already-published"),
  ASSIGNMENT_ALREADY_ARCHIVED("assignment/already-archived"),
  ACTIVE_ASSIGNMENT_NOT_PUBLISHABLE("assignment/active/not-publishable"),
  PROGRESS_NOT_CHANGEABLE_FOR_ARCHIVED_ASSIGNMENT("assignment/archived/progress-not-changeable"),
  ADVISORS_NOT_CHANGEABLE_FOR_ARCHIVED_ASSIGNMENT("assignment/archived/advisors-not-changeable"),
  ADVISOR_ALREADY_ADVISING_ASSIGNMENT("assignment/advisor-already-advising"),
  ASSIGNMENT_ADVISORS_LIMIT_REACHED("assignment/advisors-limit-reached"),
  // assignment progress reviews
  PROGRESS_REVIEW_NOT_FOUND("assignments-progress-review/not-found"),
  PROGRESS_REVIEW_NOT_CREATABLE_FOR_ARCHIVED_ASSIGNMENT(
      "assignments-progress-review/not-creatable-for-archived-assignment"),
  // FAQs
  FAQ_NOT_FOUND("faq/not-found"),
  FAQ_EXISTS_WITH_QUESTION("faq/exists-with-question"),
  FAQ_ALREADY_DRAFTED("faq/already-drafted"),
  FAQ_ALREADY_NOT_DRAFTED("faq/already-not-drafted"),
  FAQ_LABEL_ALREADY_ASSIGNED("faq/label-already-assigned"),
  FAQ_LABELS_LIMIT_REACHED("faq/labels-limit-reached"),
  // inboxes
  INBOX_NOT_FOUND("inbox/not-found"),
  INBOX_ENTRY_NOT_FOUND("inbox/entry/not-found"),
  INBOX_ENTRY_ALREADY_SEEN("inbox/entry/already-seen"),
  // labels
  LABEL_NOT_FOUND("label/not-found"),
  LABEL_EXISTS_WITH_NAME("label/exists-with-name"),
  LABEL_COLOR_INVALID_FORMAT("label/color/invalid-format"),
  LABEL_CHILDREN_LIMIT_REACHED("label/children-limit-reached"),
  LABEL_DEPTH_LIMIT_REACHED("label/depth-limit-reached"),
  // projects
  PROJECT_EXISTS_WITH_NAME("project/exists-with-name"),
  // requests
  REQUEST_NOT_FOUND("request/not-found"),
  PENDING_REQUEST_EXISTS("request/pending-exists"),
  REQUEST_ALREADY_REVIEWED("request/already-reviewed"),
  REQUEST_ALREADY_ACCEPTED("request/already-accepted"),
  REQUEST_ALREADY_DENIED("request/already-denied"),
  ASSIGNMENT_REQUESTABLE_ONLY_BY_LEADER_OF_VERIFIED_AND_UNASSIGNED_TEAM(
      "request/task-assignment/requestable-only-by-leader-of-verified-and-unassigned-team-in-space"),
  TEAM_VERIFICATION_REQUESTABLE_ONLY_BY_LEADER(
      "request/team-verification/requestable-only-by-leader"),
  ASSIGNMENT_PROGRESS_REVIEW_REQUESTABLE_ONLY_BY_LEADER_OR_ADVISORS(
      "request/assignment-progress-review/requestable-only-by-leader-or-advisors"),
  REVIEWABLE_ONLY_BY_ORGANIZER("request/reviewable-only-by-organizer"),
  REVIEWABLE_ONLY_BY_TEAM_LEADER("request/reviewable-only-by-team-leader"),
  TASK_ASSIGNMENT_REQUESTABLE_ONLY_BY_LEADER(
      "request/task-assignment/requestable-only-by-team-leader"),
  // resource comments
  RESOURCE_COMMENT_NOT_FOUND("resource-comment/not-found"),
  RESOURCE_COMMENT_CREATABLE_ONLY_BY_PARTICIPANTS(
      "resource-comment/creatable-only-by-participants"),
  RESOURCE_COMMENT_NOT_CREATABLE_ON_FOLDERS("resource-comment/not-creatable-on-folders"),
  RESOURCE_COMMENT_NOT_CREATABLE_ON_DELETED_RESOURCE(
      "resource-comment/not-creatable-on-deleted-resource"),
  RESOURCE_COMMENT_NOT_CREATABLE_ON_ARCHIVED_RESOURCE(
      "resource-comment/not-creatable-on-archived-resource"),
  RESOURCE_COMMENT_NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT(
      "resource-comment/not-creatable-in-archived-assignment"),
  RESOURCE_COMMENT_NOT_CHANGEABLE_ON_DELETED_RESOURCE(
      "resource-comment/not-changeable-on-deleted-resource"),
  RESOURCE_COMMENT_NOT_CHANGEABLE_ON_ARCHIVED_RESOURCE(
      "resource-comment/not-changeable-on-archived-resource"),
  RESOURCE_COMMENT_NOT_CHANGEABLE_IN_ARCHIVED_ASSIGNMENT(
      "resource-comment/not-changeable-in-archived-assignment"),
  RESOURCE_COMMENT_NOT_DELETABLE_ON_ARCHIVED_RESOURCE(
      "resource-comment/not-deletable-on-archived-resource"),
  // resources
  RESOURCE_NOT_FOUND("resource/not-found"),
  RESOURCE_EXISTS_WITH_NAME("resource/exists-with-name"),
  RESOURCE_ALREADY_ARCHIVED("resource/already-archived"),
  RESOURCE_ALREADY_DELETED("resource/already-deleted"),
  RESOURCE_NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT("resource/not-creatable-in-archived-assignment"),
  RESOURCE_CHILDREN_LIMIT_REACHED("resource/children-limit-reached"),
  RESOURCE_DEPTH_LIMIT_REACHED("resource/depth-limit-reached"),
  RESOURCE_NOT_CREATABLE_IN_TARGET_FOLDER("resource/not-creatable-in-target-folder"),
  RESOURCE_ROOT_NOT_CREATABLE("resource/root-not-creatable"),
  FILES_MUST_HAVE_DATA("resource/files-must-have-data"),
  FOLDERS_CANNOT_HAVE_DATA("resource/folder/cannot-have-data"),
  INVALID_RESOURCE_NAME("resource/invalid-name"),
  ONLY_FOLDERS_CAN_HAVE_CHILDREN("resource/only-folders-can-have-children"),
  RESOURCE_CREATABLE_ONLY_BY_PARTICIPANTS("resource/creatable-only-by-participants"),
  RESOURCE_NOT_MOVABLE_TO_TARGET_FOLDER("resource/not-movable-to-target-folder"),
  NON_USER_CREATED_FOLDER_NOT_CHANGEABLE("resource/non-user-created-folder-not-changeable"),
  RESOURCE_LABEL_ALREADY_ASSIGNED("resource/label-already-assigned"),
  FOLDERS_CANNOT_HAVE_LABELS("resource/folders-cannot-have-labels"),
  LABELS_NOT_CHANGEABLE_ON_DELETED_RESOURCE("resource/deleted/labels-unchangeable"),
  RESOURCE_LABELS_LIMIT_REACHED("resource/labels-limit-reached"),
  RESOURCE_COMMENTS_LABELS_LIMIT_REACHED("resource/comments-limit-reached"),
  // spaces
  SPACE_NOT_FOUND("space/not-found"),
  SPACE_EXISTS_WITH_NAME("space/exists-with-name"),
  SPACE_ALREADY_LOCKED("space/already-locked"),
  SPACE_ALREADY_UNLOCKED("space/already-unlocked"),
  SPACE_ALREADY_DISCOVERABLE("space/already-discoverable"),
  SPACE_ALREADY_HIDDEN("space/already-hidden"),
  SPACE_PASSWORDS_MATCH("space/passwords-match"),
  CANDIDATE_PASSWORD_TOO_WEAK("space/candidate-password-too-weak"),
  CANDIDATE_PASSWORD_TOO_LONG("space/candidate-password-too-long"),
  INVALID_CANDIDATE_PASSWORD("space/candidate-password-invalid"),
  ADVISOR_PASSWORD_TOO_WEAK("space/advisor-password-too-weak"),
  ADVISOR_PASSWORD_TOO_LONG("space/advisor-password-too-long"),
  INVALID_ADVISOR_PASSWORD("space/advisor-password-invalid"),
  TASK_PROPOSALS_NOT_ALLOWED_IN_SPACE("space/task-proposals-not-allowed-in-space"),
  SPACE_ANNOUNCEMENTS_LIMIT_REACHED("space/announcements-limit-reached"),
  SPACE_LABELS_LIMIT_REACHED("space/labels-limit-reached"),
  SPACE_MEMBERS_LIMIT_REACHED("space/members-limit-reached"),
  // FIXME [security] the following Space Errors should only be visible to the organizer of the
  //  space (else counts of drafted/hidden FAQs, tasks, teams, assignments are leaked)
  SPACE_FAQS_LIMIT_REACHED("space/faqs-limit-reached"),
  SPACE_TASKS_LIMIT_REACHED("space/tasks-limit-reached"),
  SPACE_TEAMS_LIMIT_REACHED("space/teams-limit-reached"),
  SPACE_ASSIGNMENTS_LIMIT_REACHED("space/assignments-limit-reached"),
  // space members
  SPACE_MEMBER_NOT_FOUND("space-member/not-found"),
  SPACE_MEMBER_EXISTS_WITH_USER("space-member/exists-with-user"),
  SPACE_MEMBER_ALREADY_LEFT("space-member/already-left"),
  SPACE_MEMBER_HAS_NOT_LEFT("space-member/has-not-left"),
  ACTIVE_SPACE_MEMBER_CANNOT_LEAVE("space-member/active/cannot-leave"),
  SPACE_MEMBER_NOT_CREATABLE_IN_LOCKED_SPACE("space-member/not-creatable-in-locked-space"),
  SPACE_MEMBER_PASSWORD_INVALID("space-member/space-password-invalid"),
  SPACE_MEMBER_ROLE_INVALID("space-member/space-role-invalid"),
  ONLY_ADVISORS_CAN_ADVISE("space-member/only-advisors-can-advise"),
  ACTIVE_ADVISORIES_LIMIT_TOO_LOW("space-member/active-advisories-limit-too-low"),
  ACTIVE_ADVISORIES_LIMIT_REACHED("space-member/active-advisories-limit-reached"),
  SPACE_ORGANIZER_CANNOT_LEAVE("space-member/organizer-cannot-leave"),
  // tasks
  TASK_NOT_FOUND("tasks/not-found"),
  TASK_EXISTS_WITH_TITLE("task/exists-with-title"),
  TASK_ALREADY_DRAFTED("task/already-drafted"),
  TASK_ALREADY_UNDRAFTED("task/already-undrafted"),
  TASK_ALREADY_ASSIGNED("task/already-assigned"),
  TITLE_NOT_CHANGEABLE_FOR_ASSIGNED_TASK("task/assigned/title-not-changeable"),
  STATEMENT_NOT_CHANGEABLE_FOR_ASSIGNED_TASK("task/assigned/statement-not-changeable"),
  DRAFTED_STATUS_NOT_CHANGEABLE_FOR_ASSIGNED_TASK("task/assigned/drafted-status-not-changeable"),
  UNDRAFTED_TASK_CREATABLE_ONLY_BY_ORGANIZER("task/undrafted-creatable-only-by-organizer"),
  TASK_LABEL_ALREADY_ASSIGNED("task/label-already-assigned"),
  TASK_LABELS_LIMIT_REACHED("task/labels-limit-reached"),
  // teams
  TEAM_NOT_FOUND("team/not-found"),
  TEAM_ALREADY_VERIFIED("team/already-verified"),
  TEAM_ALREADY_DISCOVERABLE("team/already-discoverable"),
  TEAM_ALREADY_HIDDEN("team/already-hidden"),
  TEAM_ALREADY_ASSIGNED("team/already-assigned"),
  UNVERIFIED_TEAM_NOT_ASSIGNABLE("team/unverified-not-assignable"),
  TEAM_NOT_CREATABLE_IN_LOCKED_SPACE("team/not-creatable-in-locked-space"),
  CREATOR_SPACE_ROLE_NOT_ALLOWED("team/creator-space-role-not-allowed"),
  TEAM_NOT_UNVERIFIABLE("team/not-unverifiable"),
  TEAM_MEMBERS_LIMIT_REACHED("team/members-limit-reached"),
  // team members
  TEAM_MEMBER_NOT_FOUND("team-member/not-found"),
  TEAM_MEMBER_EXISTS("team-member/exists"),
  TEAM_MEMBER_SPACE_ROLE_MUST_BE_CANDIDATE("team-member/space-role-must-be-candidate"),
  TEAM_MEMBER_HAS_ALREADY_GIVEN_PUBLISHING_CONSENT("team-member/publishing-consent-already-given"),
  TEAM_MEMBER_HAS_ALREADY_WITHHELD_PUBLISHING_CONSENT(
      "team-member/publishing-consent-already-withheld"),
  VERIFIED_TEAM_NOT_LEAVABLE("team-member/verified-team-not-leavable"),
  VERIFIED_TEAM_NOT_JOINABLE("team-member/verified-not-joinable"),
  TEAM_LEADER_CANNOT_LEAVE("team-member/leader-cannot-leave"),
  CANDIDATE_TEAM_MEMBERSHIPS_LIMIT_REACHED("team-member/candidate-team-memberships-limit-reached"),
  // topics
  TOPIC_NOT_FOUND("topic/not-found"),
  TOPIC_EXISTS_WITH_TITLE("topic/exists-with-title"),
  TOPIC_ALREADY_LOCKED("topic/already-locked"),
  TOPIC_ALREADY_UNLOCKED("topic/already-unlocked"),
  TOPIC_NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT("topic/not-creatable-in-archived-assignment"),
  TOPIC_TITLE_NOT_CHANGEABLE_IN_LOCKED_TOPIC("topic/locked/title-not-changeable"),
  TOPIC_BODY_NOT_CHANGEABLE_FOR_LOCKED_TOPIC("topic/locked/body-not-changeable"),
  TOPIC_CREATABLE_ONLY_BY_PARTICIPANTS("topic/creatable-only-by-participants"),
  TOPIC_MESSAGES_LIMIT_REACHED("topic/messages-limit-reached"),
  TOPIC_LABEL_ALREADY_ASSIGNED("topic/label-already-assigned"),
  TOPIC_LABELS_LIMIT_REACHED("topic/labels-limit-reached"),
  // topic messages
  TOPIC_MESSAGE_NOT_FOUND("topic-message/not-found"),
  TOPIC_MESSAGE_NOT_DELETABLE_IN_ARCHIVED_ASSIGNMENT(
      "topic-message/not-deletable-in-archived-assignment"),
  TOPIC_MESSAGE_NOT_CREATABLE_IN_LOCKED_TOPIC("topic-message/not-creatable-in-locked-topic"),
  TOPIC_MESSAGE_CREATABLE_ONLY_BY_PARTICIPANTS("topic-message/creatable-only-by-participants"),
  TOPIC_MESSAGE_DEPTH_LIMIT_REACHED("topic-message/depth-limit-reached"),
  TOPIC_MESSAGE_REPLIES_LIMIT_REACHED("topic-message/replies-limit-reached"),
  TOPIC_MESSAGE_TEXT_NOT_CHANGEABLE_IN_LOCKED_TOPIC(
      "topic-message/text-not-changeable-in-locked-topic"),
  // users
  USER_NOT_FOUND("user/not-found");

  private static final URI BASE_URL = URI.create("https://example.org/errors");
  private final String path;

  ProblemTypeDto(@Nonnull String path) {
    this.path = Objects.requireNonNull(path);
  }

  @JsonValue
  public @Nonnull String getName() {
    return doAsUri().toString();
  }

  public @Nonnull URI asUri() {
    return doAsUri();
  }

  private @Nonnull URI doAsUri() {
    return UriBuilder.fromUri(BASE_URL).path(path).build();
  }
}
