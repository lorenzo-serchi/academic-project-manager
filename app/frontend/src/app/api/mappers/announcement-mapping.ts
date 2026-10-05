/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Announcement } from '../../types/domain/announcement/announcement';
import { Page } from '../../types/page';
import { AnnouncementsPageDto } from '../generated/models/announcements-page-dto';
import { AnnouncementResponseDto } from '../generated/models/announcement-response-dto';
import { AnnouncementCreationCommand } from '../services/announcement/command/announcement-creation-command';
import { AnnouncementFetchOptions } from '../services/announcement/query/announcement-fetch-options';
import {
  CreateAnnouncement$Params,
  GetAnnouncement$Params,
  ListAnnouncements$Params,
} from '../generated/functions';
import { AnnouncementFetchQuery } from '../services/announcement/query/announcement-fetch-query';
import { AnnouncementListQuery } from '../services/announcement/query/announcement-list-query';
import { AnnouncementFetchOptionalFieldDto } from '../generated/models/announcement-fetch-optional-field-dto';
import { AnnouncementFetchOptionalField } from '../services/announcement/query/announcement-fetch-optional-field';
import {
  AnnouncementSortField,
  AnnouncementSortRule,
} from '../services/announcement/query/announcement-sort-rule';
import { AnnouncementSortRuleDto } from '../generated/models/announcement-sort-rule-dto';
import { AnnouncementCapabilities } from '../../types/domain/announcement/announcement-capabilities';
import { AnnouncementCapabilitiesDto } from '../generated/models/announcement-capabilities-dto';
import { toDomainCapability } from './util/capability-mapping';
import { toDomainPage, toPaginationOptionsDto } from './util/pagination-mapping';
import { AnnouncementSortFieldDto } from '../generated/models';
import { toSortRuleDto } from './util/sort-rule-mapping';

export function toDomainAnnouncementPage(pageDto: AnnouncementsPageDto): Page<Announcement> {
  return toDomainPage(pageDto, announcementDto =>
    toDomainAnnouncement({ announcement: announcementDto }),
  );
}

export function toDomainAnnouncement({
  announcement: announcementDto,
  capabilities: capabilitiesDto,
}: AnnouncementResponseDto): Announcement {
  return {
    id: announcementDto.id,
    spaceId: announcementDto.spaceId,
    title: announcementDto.title,
    message: announcementDto.message,
    createdAt: new Date(announcementDto.createdAt),
    modifiedAt: announcementDto.modifiedAt != null ? new Date(announcementDto.modifiedAt) : null,
    capabilities:
      capabilitiesDto !== undefined ? toDomainAnnouncementCapabilities(capabilitiesDto) : undefined,
  };
}

export function toDomainAnnouncementCapabilities(
  capabilitiesDto: AnnouncementCapabilitiesDto,
): AnnouncementCapabilities {
  return {
    canChangeTitle: toDomainCapability(capabilitiesDto.canChangeTitle),
    canChangeMessage: toDomainCapability(capabilitiesDto.canChangeMessage),
    canDelete: toDomainCapability(capabilitiesDto.canDelete),
  };
}

export function toAnnouncementCreationDto(
  creationCmd: AnnouncementCreationCommand,
  fetchOptions?: AnnouncementFetchOptions,
): CreateAnnouncement$Params {
  return {
    body: {
      spaceId: creationCmd.spaceId,
      title: creationCmd.title,
      message: creationCmd.message,
    },
    ...toFetchOptionsDto(fetchOptions),
  };
}

export function toAnnouncementFetchDto(fetchQuery: AnnouncementFetchQuery): GetAnnouncement$Params {
  return {
    id: fetchQuery.id,
    ...toFetchOptionsDto(fetchQuery.fetchOptions),
  };
}

export function toAnnouncementListDto(
  listQuery?: AnnouncementListQuery,
): ListAnnouncements$Params | undefined {
  if (listQuery === undefined) return undefined;
  return {
    space_id: listQuery.spaceId,
    title_contains: listQuery.titleContains,
    message_contains: listQuery.messageContains,
    created_after_or_at: listQuery.createdAfterOrAt?.toISOString(),
    created_before: listQuery.createdBefore?.toISOString(),
    sort: toAnnouncementSortRulesDto(listQuery.sortRules),
    ...toPaginationOptionsDto(listQuery),
  };
}

export function toAnnouncementSortRulesDto(
  sortRules?: AnnouncementSortRule[],
): AnnouncementSortRuleDto[] | undefined {
  if (sortRules === undefined) return undefined;
  return sortRules.map(sortRule =>
    toSortRuleDto(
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

function toFetchOptionsDto(
  fetchOptions?: AnnouncementFetchOptions,
): Omit<GetAnnouncement$Params, 'id'> | undefined {
  if (fetchOptions === undefined) return undefined;
  return {
    include: fetchOptions.fieldsToInclude?.map(toFetchOptionalFieldDto),
  };
}

function toFetchOptionalFieldDto(
  optionalField: AnnouncementFetchOptionalField,
): AnnouncementFetchOptionalFieldDto {
  switch (optionalField) {
    case AnnouncementFetchOptionalField.Capabilities:
      return AnnouncementFetchOptionalFieldDto.Capabilities;
  }
}
