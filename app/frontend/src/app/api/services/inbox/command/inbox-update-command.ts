/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { InboxSubscription } from '../../../../types/domain/inbox/inbox-subscription';

export interface InboxUpdateCommand {
  subscriptions: InboxSubscription[];
}
