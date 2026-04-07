/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { LabelSummary } from '../label/label-summary';
import { AssignmentScore } from '../assignment/assignment-score';
import { SpaceMemberSummary } from '../space-member/space-member-summary';
import { ResourceSummary } from './resource-summary';
import { Page } from '../page';

export interface Resource {
  id: string;
  path: string;
  name: string;
  folder: boolean;
  size: number;
  mediaType?: string;
  parentFolder?: ResourceSummary;
  childrenResources: Page<ResourceSummary>;
  assignmentId: string;
  assignmentScore?: AssignmentScore;
  taskTitle: string;
  labels: LabelSummary[];
  creator: SpaceMemberSummary;
  createdAt: Date;
}
