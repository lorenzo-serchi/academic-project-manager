/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface ResourceCreationCommand {
  assignmentId: string;
  resourceName: string;
  parentFolderId: string | null;
  blob?: Blob;
}
