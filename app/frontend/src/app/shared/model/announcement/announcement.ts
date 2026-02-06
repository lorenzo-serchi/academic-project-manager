/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface Announcement {
  id: string;
  spaceId: string;
  title: string;
  message: string;
  createdAt: Date;
  modifiedAt: Date;
}
