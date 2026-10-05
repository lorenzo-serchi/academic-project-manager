/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface TaskAssignmentRequestCreationCommand {
  message: string;
  taskId: string;
  teamId: string;
}
