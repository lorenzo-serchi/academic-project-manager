import { inject, Injectable } from '@angular/core';
import { Inbox } from '../../../../shared/model/inbox/inbox';
import { InboxDto } from '../../generated/models/inbox-dto';
import { UpdateTypeMapper } from './update-type.mapper';
import { UpdatePreferencesDto } from '../../generated/models/update-preferences-dto';
import { UpdatePreferences } from '../../../../shared/model/inbox/update-preferences';

@Injectable({
  providedIn: 'root',
})
export class InboxMapper {
  toDomain(inboxDto: InboxDto): Inbox {
    return {
      id: inboxDto.id,
      updatePreferences: this.mapUpdatePreferences(inboxDto.updatePreferences),
      unseenUpdatesCount: inboxDto.unseenUpdatesCount,
    };
  }

  mapUpdatePreferences(preferencesDto: UpdatePreferencesDto): UpdatePreferences {
    return {
      milestoneCreated: preferencesDto.milestoneCreated,
      resourceCreated: preferencesDto.resourceCreated,
      studentJoinedSpace: preferencesDto.studentJoinedSpace,
      topicCreated: preferencesDto.topicCreated,
    };
  }
}
