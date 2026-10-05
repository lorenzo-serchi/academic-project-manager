/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Page } from '../../page';
import { TreeNode } from '../../tree/tree';
import { LabelCapabilities } from './label-capabilities';

export interface Label extends TreeNode<Label> {
  id: string;
  name: string;
  description: string;
  createdAt: Date;
  modifiedAt: Date | null;
  color: string;
  childrenCount: number;
  parentId: string | null;
  spaceId?: string;
  ancestors?: Page<Label>;
  children?: Page<Label>;
  capabilities?: LabelCapabilities;
}
