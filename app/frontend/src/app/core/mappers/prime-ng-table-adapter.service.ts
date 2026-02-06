/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Injectable } from '@angular/core';
import { SortDirection } from '../../shared/model/sort-direction';

@Injectable({
  providedIn: 'root',
})
export class PrimeNgTableAdapterService {
  toSortDirection(order: number): SortDirection {
    if (order > 0) {
      return SortDirection.Asc;
    }
    return SortDirection.Desc;
  }

  toSortRule<T>(
    fields: string | string[],
    order: number,
    mapper: (arg0: string, arg1: SortDirection) => T,
  ): T[] {
    if (Array.isArray(fields)) {
      return fields.map(field => {
        return mapper(field, this.toSortDirection(order));
      });
    } else {
      return [mapper(fields, this.toSortDirection(order))];
    }
  }
}
