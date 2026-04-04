/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface AssignmentProgressReviewedPayload {
  progress: number;
  reviewId: string;
  taskTitle: string;
  assignmentId: string;
}
