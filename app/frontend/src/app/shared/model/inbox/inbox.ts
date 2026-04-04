/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UpdatePreferences } from './update-preferences';

export interface Inbox {
  id: string;
  updatePreferences: UpdatePreferences;
  unseenUpdatesCount: number;
}
