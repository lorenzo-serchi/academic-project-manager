/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceMember } from '../space-member/space-member';
import { AssignmentSummary } from '../assignment/assignment-summary';
import { LabelSummary } from '../label/label-summary';

export interface Task {
  id: string;
  title: string;
  spaceId: string;
  spaceName: string;
  statement: string;
  drafted: boolean;
  assignment?: AssignmentSummary;
  creator: SpaceMember;
  createdAt: Date;
  modifiedAt: Date;
  labels: LabelSummary[];
  userCanRequest: boolean;
}
