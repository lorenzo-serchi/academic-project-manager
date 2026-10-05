/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { InboxDto } from '../generated/models/inbox-dto';
import { Inbox } from '../../types/domain/inbox/inbox';
import { InboxUpdateCommand } from '../services/inbox/command/inbox-update-command';
import { InboxFetchOptions } from '../services/inbox/query/inbox-fetch-options';
import { UpdateInbox$Params } from '../generated/fn/inbox/update-inbox';
import { InboxFetchOptionalField } from '../services/inbox/query/inbox-fetch-optional-field';
import { InboxFetchOptionalFieldDto } from '../generated/models/inbox-fetch-optional-field-dto';
import { toDomainUpdateType, toUpdateTypeDto } from './inbox-entry-mapping';

export function toDomainInbox(inboxDto: InboxDto): Inbox {
  return {
    unseenUpdatesCount: inboxDto.unseenUpdatesCount,
    subscriptions:
      inboxDto.subscriptions !== undefined
        ? inboxDto.subscriptions.map(subscriptionDto => ({
            type: toDomainUpdateType(subscriptionDto.type),
            active: subscriptionDto.active,
          }))
        : undefined,
  };
}

export function toUpdateInboxDto(
  updateCmd: InboxUpdateCommand,
  fetchOptions?: InboxFetchOptions,
): UpdateInbox$Params {
  return {
    include: fetchOptions?.fieldsToInclude?.map(toFetchOptionalFieldDto),
    body: {
      subscriptions: updateCmd.subscriptions.map(subscription => ({
        type: toUpdateTypeDto(subscription.type),
        active: subscription.active,
      })),
    },
  };
}

function toFetchOptionalFieldDto(
  optionalField: InboxFetchOptionalField,
): InboxFetchOptionalFieldDto {
  switch (optionalField) {
    case InboxFetchOptionalField.Subscriptions:
      return InboxFetchOptionalFieldDto.Subscriptions;
  }
}
