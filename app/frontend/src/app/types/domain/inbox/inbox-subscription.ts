/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UpdateType } from '../inbox-entry/update-type';

export interface InboxSubscription {
  type: UpdateType;
  active: boolean;
}
