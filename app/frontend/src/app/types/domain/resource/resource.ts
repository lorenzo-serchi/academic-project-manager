/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Label } from '../label/label';
import { AssignmentScore } from '../assignment/assignment-score';
import { Page } from '../../page';
import { FolderType } from './folder-type';
import { TreeNode } from '../../tree/tree';
import { ResourceCapabilities } from './resource-capabilities';
import { SpaceMember } from '../space-member/space-member';

export interface Resource extends TreeNode<Resource> {
  id: string;
  folder: boolean;
  folderType: FolderType | null;
  name: string;
  nameWithExtension: string;
  path: string[];
  fullPath: string[];
  fullPathWithExtension: string;
  mediaType: string | null;
  size: number;
  createdAt: Date;
  childrenCount: number;
  deletedAt: Date | null;
  archivedAt: Date | null;
  parentId: string | null;
  creator?: SpaceMember;
  assignmentId?: string;
  assignmentScore?: AssignmentScore | null;
  taskTitle?: string;
  labels?: Page<Label>;
  children?: Page<Resource>;
  ancestors?: Page<Resource>;
  capabilities?: ResourceCapabilities;
}
