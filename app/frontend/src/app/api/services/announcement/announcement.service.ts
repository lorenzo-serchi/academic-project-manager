/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import {
  listAnnouncements,
  ListAnnouncements$Params,
} from '../../generated/fn/announcements/list-announcements';
import { AnnouncementListQuery } from './query/announcement-list-query';
import { Announcement } from '../../../types/domain/announcement/announcement';
import { Page } from '../../../types/page';
import { AnnouncementCreationCommand } from './command/announcement-creation-command';
import {
  createAnnouncement,
  CreateAnnouncement$Params,
} from '../../generated/fn/announcements/create-announcement';
import openApiSpec from '../../../../../../shared/openapi/openapi.json';
import { AnnouncementFetchOptions } from './query/announcement-fetch-options';
import { AnnouncementFetchQuery } from './query/announcement-fetch-query';
import { getAnnouncement, GetAnnouncement$Params } from '../../generated/functions';
import {
  toAnnouncementCreationDto,
  toAnnouncementFetchDto,
  toAnnouncementListDto,
  toDomainAnnouncement,
  toDomainAnnouncementPage,
} from '../../mappers/announcement-mapping';
import { Api } from '../../generated/api';

@Injectable({
  providedIn: 'root',
})
export class AnnouncementService {
  // FIXME [performance] [before-prod] importing the whole OpenAPI spec causes an unacceptable
  //  increase in bundle size
  public static readonly titleMaxLength =
    openApiSpec.components.schemas.AnnouncementCreation.properties.title.maxLength;
  public static readonly messageMaxLength =
    openApiSpec.components.schemas.AnnouncementCreation.properties.message.maxLength;
  private readonly api = inject(Api);

  createAnnouncement(
    creationCmd: AnnouncementCreationCommand,
    fetchOptions?: AnnouncementFetchOptions,
  ): Observable<Announcement> {
    const params: CreateAnnouncement$Params = toAnnouncementCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createAnnouncement, params).pipe(map(toDomainAnnouncement));
  }

  getAnnouncement(fetchQuery: AnnouncementFetchQuery): Observable<Announcement> {
    const params: GetAnnouncement$Params = toAnnouncementFetchDto(fetchQuery);
    return this.api.invoke(getAnnouncement, params).pipe(map(toDomainAnnouncement));
  }

  listAnnouncements(listQuery?: AnnouncementListQuery): Observable<Page<Announcement>> {
    const params: ListAnnouncements$Params | undefined = toAnnouncementListDto(listQuery);
    return this.api.invoke(listAnnouncements, params).pipe(map(toDomainAnnouncementPage));
  }
}
