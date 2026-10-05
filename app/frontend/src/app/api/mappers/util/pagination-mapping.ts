/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Page } from '../../../types/page';
import { ListQuery } from '../../../types/list-query';
import { PaginationOptionsDto } from '../../dto/pagination-options-dto';
import { PaginationDirection } from '../../../types/pagination-direction';
import { CursorDirectionDto } from '../../generated/models/cursor-direction-dto';

export function toDomainPage<D, E>(
  pageDto: { count?: number; items: D[]; nextCursor?: string },
  itemMapper: (itemDto: D) => E,
): Page<E> {
  return {
    count: pageDto.count ?? 0,
    items: pageDto.items.map(itemDto => itemMapper(itemDto)),
    nextCursor: pageDto.nextCursor,
  };
}

export function toPaginationOptionsDto(listQuery: ListQuery): PaginationOptionsDto {
  return {
    limit: listQuery.limit,
    cursor: listQuery.cursor,
    direction:
      listQuery.direction !== undefined
        ? (() => {
            switch (listQuery.direction) {
              case PaginationDirection.Next:
                return CursorDirectionDto.Next;
              case PaginationDirection.Prev:
                return CursorDirectionDto.Prev;
            }
          })()
        : undefined,
  };
}
