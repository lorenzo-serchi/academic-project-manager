/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicUrgency } from './topic-urgency';
import { Label } from '../label/label';
import { Page } from '../../page';
import { TopicMessage } from '../topic-message/topic-message';
import { TopicCapabilities } from './topic-capabilities';
import { SpaceMember } from '../space-member/space-member';

export interface Topic {
  id: string;
  title: string;
  body: string;
  urgency: TopicUrgency;
  locked: boolean;
  createdAt: Date;
  modifiedAt: Date | null;
  lastActiveAt: Date;
  messageCount: number;
  creator?: SpaceMember;
  labels?: Page<Label>;
  rootMessages?: Page<TopicMessage>;
  capabilities?: TopicCapabilities;
}
