/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { AnnouncementDto } from '../../generated/models/announcement-dto';
import { AnnouncementsPageDto } from '../../generated/models/announcements-page-dto';
import { ListAnnouncements$Params } from '../../generated/fn/announcements/list-announcements';
import { AnnouncementSortRuleDto } from '../../generated/models/announcement-sort-rule-dto';
import { SortRuleMapper } from '../sort-rule.mapper';
import { AnnouncementSortFieldDto } from '../../generated/models';
import { PaginationMapper } from '../pagination.mapper';
import { Announcement } from '../../../../shared/model/announcement/announcement';
import { Page } from '../../../../shared/model/page';
import { ListAnnouncementsQuery } from '../../../../shared/model/announcement/list-announcements-query';
import {
  AnnouncementSortField,
  AnnouncementSortRule,
} from '../../../../shared/model/announcement/announcement-sort-rule';

@Injectable({
  providedIn: 'root',
})
export class AnnouncementMapper {
  private readonly sortRuleMapper = inject(SortRuleMapper);
  private readonly paginationMapper = inject(PaginationMapper);

  toDomainPage(pageDto: AnnouncementsPageDto): Page<Announcement> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(announcementDto => this.toDomain(announcementDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomain(announcementDto: AnnouncementDto): Announcement {
    return {
      id: announcementDto.id,
      spaceId: announcementDto.spaceId,
      title: announcementDto.title,
      message: announcementDto.message,
      createdAt: new Date(announcementDto.createdAt),
      modifiedAt: new Date(announcementDto.modifiedAt),
    };
  }

  toDto(query: ListAnnouncementsQuery | undefined): ListAnnouncements$Params | undefined {
    if (query === undefined) return undefined;
    return {
      title_contains: query.title_contains,
      created_after: query.created_after?.toISOString(),
      created_before: query.created_before?.toISOString(),
      message_contains: query.message_contains,
      space_id: query.space_id,
      sort: this.toSortRuleDto(query.sort),
      limit: query.limit,
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toSortRuleDto(
    sortRules: AnnouncementSortRule[] | undefined,
  ): AnnouncementSortRuleDto[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case AnnouncementSortField.CreatedAt:
              return AnnouncementSortFieldDto.CreatedAt;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
