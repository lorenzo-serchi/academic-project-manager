/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Injectable } from '@angular/core';
import { CursorDirectionDto } from '../generated/models/cursor-direction-dto';
import { PaginationDirection } from '../../../shared/model/pagination-direction';

@Injectable({
  providedIn: 'root',
})
export class PaginationMapper {
  public toPaginationDirectionDto(
    paginationDirection: PaginationDirection | undefined,
  ): CursorDirectionDto | undefined {
    switch (paginationDirection) {
      case PaginationDirection.Next:
        return CursorDirectionDto.Next;
      case PaginationDirection.Prev:
        return CursorDirectionDto.Prev;
      case undefined:
        return undefined;
    }
  }
}
