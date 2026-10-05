/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export enum UpdateType {
  SuccessfullyJoinedTeam = 'successfully_joined_team',
  TeamVerificationRequested = 'team_verification_requested',
  TaskAssignmentRequested = 'task_assignment_requested',
  AssignmentProgressReviewRequested = 'assignment_progress_review_requested',
  TeamJoinRequested = 'team_join_requested',
  RequestDenied = 'request_denied',
  RequestAccepted = 'request_accepted',
  RequestCancelled = 'request_cancelled',
  TeamVerified = 'team_verified',
  AssignmentCreated = 'assignment_created',
  AssignmentProgressReviewed = 'assignment_progress_reviewed',
  StudentJoinedSpace = 'student_joined_space',
  AssignmentMilestoneCreated = 'assignment_milestone_created',
  TopicCreated = 'topic_created',
  ResourceCreated = 'resource_created',
  AnnouncementCreated = 'announcement_created',
}
