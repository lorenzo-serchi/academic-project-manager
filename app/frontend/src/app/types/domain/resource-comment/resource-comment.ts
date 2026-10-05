/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResourceCommentCapabilities } from './resource-comment-capabilities';
import { SpaceMember } from '../space-member/space-member';

export interface ResourceComment {
  id: string;
  text: string;
  creator: SpaceMember;
  createdAt: Date;
  modifiedAt: Date | null;
  capabilities?: ResourceCommentCapabilities;
}
