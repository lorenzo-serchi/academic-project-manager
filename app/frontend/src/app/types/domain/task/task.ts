/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceMember } from '../space-member/space-member';
import { Label } from '../label/label';
import { Assignment } from '../assignment/assignment';
import { TaskStatus } from './task-status';
import { TaskCapabilities } from './task-capabilities';
import { Page } from '../../page';

export interface Task {
  id: string;
  title: string;
  statement: string;
  status: TaskStatus;
  createdAt: Date;
  modifiedAt: Date | null;
  pendingRequestsCount: number;
  creator?: SpaceMember;
  assignment?: Assignment;
  spaceId?: string;
  spaceName?: string;
  labels?: Page<Label>;
  capabilities?: TaskCapabilities;
}
