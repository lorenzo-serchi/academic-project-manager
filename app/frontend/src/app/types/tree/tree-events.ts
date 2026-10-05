/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TreeNode } from './tree';

export interface TreeNodeSelectedEvent<V> {
  event: Event;
  node: TreeNode<V>;
}
