import { inject, Injectable } from '@angular/core';
import { InboxApi } from '../../api/generated/services';
import { UpdateMapper } from '../../api/mappers/inbox/update-mapper.service';
import { map, Observable } from 'rxjs';
import { Page } from '../../../shared/model/page';
import { Update } from '../../../shared/model/inbox/update';
import { ListUpdatesQuery } from '../../../shared/model/inbox/list-updates-query';
import { GetUpdates$Params } from '../../api/generated/fn/inbox/get-updates';
import { Inbox } from '../../../shared/model/inbox/inbox';
import { InboxMapper } from '../../api/mappers/inbox/inbox.mapper';

@Injectable({
  providedIn: 'root',
})
export class InboxService {
  private readonly inboxApi = inject(InboxApi);
  private readonly updateMapper = inject(UpdateMapper);
  private readonly inboxMapper = inject(InboxMapper);

  markUpdateAsSeen(updateId: string): Observable<Update> {
    return this.inboxApi.changeUpdate({ id: updateId, body: { seen: true } }).pipe(
      map(updateDto => {
        return this.updateMapper.toDomain(updateDto);
      }),
    );
  }

  getInbox(): Observable<Inbox> {
    return this.inboxApi.getInbox().pipe(
      map(inboxDto => {
        return this.inboxMapper.toDomain(inboxDto);
      }),
    );
  }

  listUpdates(query: ListUpdatesQuery): Observable<Page<Update>> {
    const params: GetUpdates$Params | undefined = this.updateMapper.toDto(query);
    return this.inboxApi.getUpdates(params).pipe(
      map(updatesPageDto => {
        return this.updateMapper.toDomainPage(updatesPageDto);
      }),
    );
  }
}
