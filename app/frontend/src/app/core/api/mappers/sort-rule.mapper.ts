/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Injectable } from '@angular/core';
import { SortDirectionDto } from '../generated/models/sort-direction-dto';
import { SortDirection } from '../../../shared/model/sort-direction';

@Injectable({
  providedIn: 'root',
})
export class SortRuleMapper {
  public toDto(sortField: string, sortDirection: SortDirection): string {
    return sortField + ':' + this.toSortDirectionDto(sortDirection);
  }

  private toSortDirectionDto(sortDirection: SortDirection): SortDirectionDto {
    switch (sortDirection) {
      case SortDirection.Asc:
        return SortDirectionDto.Asc;
      case SortDirection.Desc:
        return SortDirectionDto.Desc;
    }
  }
}
