/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { AnnouncementsApi } from '../../api/generated/services';
import { map, Observable } from 'rxjs';
import { AnnouncementMapper } from '../../api/mappers/announcements/announcement.mapper';
import { ListAnnouncements$Params } from '../../api/generated/fn/announcements/list-announcements';
import { ListAnnouncementsQuery } from '../../../shared/model/announcement/list-announcements-query';
import { Announcement } from '../../../shared/model/announcement/announcement';
import { Page } from '../../../shared/model/page';

@Injectable({
  providedIn: 'root',
})
export class AnnouncementsService {
  private readonly announcementsApi = inject(AnnouncementsApi);
  private readonly announcementMapper = inject(AnnouncementMapper);

  listAnnouncements(query?: ListAnnouncementsQuery): Observable<Page<Announcement>> {
    const params: ListAnnouncements$Params | undefined = this.announcementMapper.toDto(query);
    return this.announcementsApi.listAnnouncements(params).pipe(
      map(announcementPageDto => {
        return this.announcementMapper.toDomainPage(announcementPageDto);
      }),
    );
  }

  getAnnouncement(id: string): Observable<Announcement> {
    return this.announcementsApi
      .getAnnouncement({ id: id })
      .pipe(map(announcementDto => this.announcementMapper.toDomain(announcementDto)));
  }
}
