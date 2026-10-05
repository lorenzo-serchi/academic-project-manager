/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface AssignmentCreatedPayload {
  assignmentId: string;
  spaceId: string;
  spaceName: string;
  taskTitle: string;
}
