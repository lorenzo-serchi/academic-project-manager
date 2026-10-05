/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UpdateType } from './update-type';
import { UpdatePayload } from './payloads/update-payload';

export interface InboxEntry {
  id: string;
  seen: boolean;
  createdAt: Date;
  type: UpdateType;
  payload?: UpdatePayload;
}
