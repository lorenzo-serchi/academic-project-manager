/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicUrgency } from '../../../../types/domain/topic/topic-urgency';

export interface TopicCreationCommand {
  assignmentId: string;
  title: string;
  body: string;
  urgency?: TopicUrgency;
  labelIds?: string[];
}
