/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { InboxSubscription } from './inbox-subscription';

export interface Inbox {
  unseenUpdatesCount: number;
  subscriptions?: InboxSubscription[];
}
