/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TopicMessageCapabilities } from './topic-message-capabilities';
import { SpaceMember } from '../space-member/space-member';

export interface TopicMessage {
  id: string;
  text: string;
  createdAt: Date;
  modifiedAt: Date | null;
  creator: SpaceMember;
  parentMessageId: string | null;
  replyCount: number;
  capabilities?: TopicMessageCapabilities;
}
