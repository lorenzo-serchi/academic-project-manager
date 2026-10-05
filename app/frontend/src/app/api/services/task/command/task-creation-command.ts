/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface TaskCreationCommand {
  spaceId: string;
  title: string;
  statement?: string;
  drafted?: boolean;
  labelIds?: string[];
}
