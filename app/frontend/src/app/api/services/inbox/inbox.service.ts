/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { Page } from '../../../types/page';
import { InboxEntryListQuery } from './query/inbox-entry-list-query';
import { Inbox } from '../../../types/domain/inbox/inbox';
import { InboxUpdateCommand } from './command/inbox-update-command';
import { updateInbox, UpdateInbox$Params } from '../../generated/fn/inbox/update-inbox';
import {
  getInbox,
  getInboxEntries,
  GetInboxEntries$Params,
  updateInboxEntry,
} from '../../generated/functions';
import { InboxEntry } from '../../../types/domain/inbox-entry/inbox-entry';
import { Api } from '../../generated/api';
import { toDomainInbox, toUpdateInboxDto } from '../../mappers/inbox-mapping';
import {
  toDomainInboxEntry,
  toDomainInboxEntryPage,
  toInboxEntryListDto,
} from '../../mappers/inbox-entry-mapping';

@Injectable({
  providedIn: 'root',
})
export class InboxService {
  private readonly api = inject(Api);

  updateInbox(updateCmd: InboxUpdateCommand): Observable<Inbox> {
    const params: UpdateInbox$Params = toUpdateInboxDto(updateCmd);
    return this.api.invoke(updateInbox, params).pipe(map(toDomainInbox));
  }

  getInbox(): Observable<Inbox> {
    return this.api.invoke(getInbox).pipe(map(toDomainInbox));
  }

  markInboxEntryAsSeen(updateId: string): Observable<InboxEntry> {
    return this.api
      .invoke(updateInboxEntry, { id: updateId, body: [{ seen: true }] })
      .pipe(map(toDomainInboxEntry));
  }

  listInboxEntries(query: InboxEntryListQuery): Observable<Page<InboxEntry>> {
    const params: GetInboxEntries$Params | undefined = toInboxEntryListDto(query);
    return this.api.invoke(getInboxEntries, params).pipe(map(toDomainInboxEntryPage));
  }
}
