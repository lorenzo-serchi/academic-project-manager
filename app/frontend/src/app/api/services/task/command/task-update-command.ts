/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TaskStatus } from '../../../../types/domain/task/task-status';

export interface TaskUpdateCommand {
  title?: string;
  statement?: string;
  status?: TaskStatus;
}
