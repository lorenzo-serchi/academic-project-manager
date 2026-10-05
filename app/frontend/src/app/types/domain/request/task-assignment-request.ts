/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface TaskAssignmentRequest {
  teamId: string;
  taskId: string;
  assignmentId?: string;
}
