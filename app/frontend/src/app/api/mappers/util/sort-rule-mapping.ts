/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SortDirection } from '../../../types/sort-direction';
import { SortDirectionDto } from '../../generated/models/sort-direction-dto';

export function toSortRuleDto(sortField: string, sortDirection: SortDirection): string {
  return sortField + ':' + toSortDirectionDto(sortDirection);
}

function toSortDirectionDto(sortDirection: SortDirection): SortDirectionDto {
  switch (sortDirection) {
    case SortDirection.Asc:
      return SortDirectionDto.Asc;
    case SortDirection.Desc:
      return SortDirectionDto.Desc;
  }
}
