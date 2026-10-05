/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface LabelCreationCommand {
  spaceId: string;
  name: string;
  description: string;
  color?: string;
  parentLabelId?: string;
}
