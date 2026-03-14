/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { ListSpaces$Params } from '../../generated/fn/spaces/list-spaces';
import { PaginationMapper } from '../pagination.mapper';
import { SpacesPageDto } from '../../generated/models/spaces-page-dto';
import { SpaceDto } from '../../generated/models/space-dto';
import { UserMapper } from '../user/user.mapper';
import { SpaceSortRuleDto } from '../../generated/models/space-sort-rule-dto';
import { SortRuleMapper } from '../sort-rule.mapper';
import { SpaceSortFieldDto } from '../../generated/models/space-sort-field-dto';
import { Page } from '../../../../shared/model/page';
import { Space } from '../../../../shared/model/space/space';
import { ListSpacesQuery } from '../../../../shared/model/space/list-spaces-query';
import { SpaceSortField, SpaceSortRule } from '../../../../shared/model/space/space-sort-rule';
import { SpaceSummary } from '../../../../shared/model/space/space-summary';
import { SpaceSummaryDto } from '../../generated/models/space-summary-dto';

@Injectable({
  providedIn: 'root',
})
export class SpaceMapper {
  private readonly userMapper = inject(UserMapper);
  private readonly paginationMapper = inject(PaginationMapper);
  private readonly sortRuleMapper = inject(SortRuleMapper);

  toDomainPage(pageDto: SpacesPageDto): Page<SpaceSummary> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(spaceSummaryDto => this.toDomainSummary(spaceSummaryDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomainSummary(spaceSummaryDto: SpaceSummaryDto): SpaceSummary {
    return {
      id: spaceSummaryDto.id,
      name: spaceSummaryDto.name,
      descriptionSummary: spaceSummaryDto.descriptionSummary,
      discoverable: spaceSummaryDto.discoverable,
      locked: spaceSummaryDto.locked,
      createdAt: new Date(spaceSummaryDto.createdAt),
      organizer: this.userMapper.toDomainSummary(spaceSummaryDto.organizer),
      membersCount: spaceSummaryDto.membersCount,
    };
  }

  toDomain(spaceDto: SpaceDto): Space {
    return {
      id: spaceDto.id,
      name: spaceDto.name,
      description: spaceDto.description,
      discoverable: spaceDto.discoverable,
      locked: spaceDto.locked,
      createdAt: new Date(spaceDto.createdAt),
      organizer: this.userMapper.toDomainSummary(spaceDto.organizer),
      membersCount: spaceDto.membersCount,
    };
  }

  toDto(query: ListSpacesQuery | undefined): ListSpaces$Params | undefined {
    if (query === undefined) return undefined;
    return {
      text_search_query: query.text_search_query,
      created_after: query.created_after?.toISOString(),
      created_before: query.created_before?.toISOString(),
      discoverable: query.discoverable,
      locked: query.locked,
      member: query.member,
      name_contains: query.name_contains,
      organizer_id_in: query.organizer_id_in,
      sort: this.toSortRuleDto(query.sort),
      limit: query.limit,
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toSortRuleDto(sortRules: SpaceSortRule[] | undefined): SpaceSortRuleDto[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case SpaceSortField.Name:
              return SpaceSortFieldDto.Name;
            case SpaceSortField.CreatedAt:
              return SpaceSortFieldDto.CreatedAt;
            case SpaceSortField.MembersCount:
              return SpaceSortFieldDto.MembersCount;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
