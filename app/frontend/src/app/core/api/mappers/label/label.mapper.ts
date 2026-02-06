/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { LabelSummaryDto } from '../../generated/models/label-summary-dto';
import { LabelDto } from '../../generated/models/label-dto';
import { ListLabels$Params } from '../../generated/fn/labels/list-labels';
import { PaginationMapper } from '../pagination.mapper';
import { LabelSortRuleDto } from '../../generated/models/label-sort-rule-dto';
import { SortRuleMapper } from '../sort-rule.mapper';
import { LabelFieldDto, LabelSortFieldDto, LabelsPageDto } from '../../generated/models';
import { LabelSummary } from '../../../../shared/model/label/label-summary';
import { Page } from '../../../../shared/model/page';
import { ListLabelsQuery } from '../../../../shared/model/label/list-labels-query';
import { LabelSortField, LabelSortRule } from '../../../../shared/model/label/label-sort-rule';
import { LabelField } from '../../../../shared/model/label/label-field';
import { Label } from '../../../../shared/model/label/label';

@Injectable({
  providedIn: 'root',
})
export class LabelMapper {
  private readonly sortRuleMapper = inject(SortRuleMapper);
  private readonly paginationMapper = inject(PaginationMapper);

  toDomainPage(pageDto: LabelsPageDto): Page<LabelSummary> {
    return {
      count: pageDto.count ?? 0,
      data: pageDto.data.map(labelSummaryDto => this.toDomainSummary(labelSummaryDto)),
      nextCursor: pageDto.nextCursor,
    };
  }

  toDomain(labelDto: LabelDto): Label {
    return {
      id: labelDto.id,
      name: labelDto.name,
      description: labelDto.description,
      color: labelDto.color,
      parentLabel: labelDto.parentLabel ? this.toDomainSummary(labelDto.parentLabel) : undefined,
      childrenLabels: labelDto.childrenLabels.map(labelSummaryDto =>
        this.toDomainSummary(labelSummaryDto),
      ),
      spaceId: labelDto.spaceId,
      createdAt: new Date(labelDto.createdAt),
      modifiedAt: new Date(labelDto.modifiedAt),
    };
  }

  toDomainSummary(labelSummaryDto: LabelSummaryDto): LabelSummary {
    return {
      id: labelSummaryDto.id,
      name: labelSummaryDto.name,
      description: labelSummaryDto.description,
      color: labelSummaryDto.color,
      childrenCount: labelSummaryDto.childrenCount,
      parentLabelId: labelSummaryDto.parentLabelId,
      childrenLabels:
        labelSummaryDto.childrenLabels == undefined
          ? undefined
          : labelSummaryDto.childrenLabels.map(childLabel => this.toDomainSummary(childLabel)),
    };
  }

  toDto(query: ListLabelsQuery | undefined): ListLabels$Params | undefined {
    if (query === undefined) return undefined;
    return {
      id_in: query.id_in,
      space_id: query.space_id,
      name_contains: query.name_contains,
      has_parent: query.has_parent,
      include: query.include?.map(includeField => {
        switch (includeField) {
          case LabelField.ChildrenLabels:
            return LabelFieldDto.ChildrenLabels;
        }
      }),
      sort: this.toSortRuleDto(query.sort),
      limit: query.limit,
      cursor: query.cursor,
      direction: this.paginationMapper.toPaginationDirectionDto(query.direction),
    };
  }

  private toSortRuleDto(sortRules: LabelSortRule[] | undefined): LabelSortRuleDto[] | undefined {
    if (sortRules === undefined) return undefined;
    return sortRules.map(sortRule =>
      this.sortRuleMapper.toDto(
        (() => {
          switch (sortRule.sortField) {
            case LabelSortField.Name:
              return LabelSortFieldDto.Name;
            case LabelSortField.CreatedAt:
              return LabelSortFieldDto.CreatedAt;
          }
        })(),
        sortRule.sortDirection,
      ),
    );
  }
}
