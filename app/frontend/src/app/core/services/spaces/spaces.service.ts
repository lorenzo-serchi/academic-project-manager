/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { SpacesApi } from '../../api/generated/services';
import { ListSpaces$Params } from '../../api/generated/fn/spaces/list-spaces';
import { SpaceMapper } from '../../api/mappers/space/space.mapper';
import { map, Observable } from 'rxjs';
import { ListSpacesQuery } from '../../../shared/model/space/list-spaces-query';
import { Page } from '../../../shared/model/page';
import { Space } from '../../../shared/model/space/space';
import { SpaceSummary } from '../../../shared/model/space/space-summary';

@Injectable({
  providedIn: 'root',
})
export class SpacesService {
  private readonly spacesApi = inject(SpacesApi);
  private readonly spaceMapper = inject(SpaceMapper);

  listSpaces(query?: ListSpacesQuery): Observable<Page<SpaceSummary>> {
    const params: ListSpaces$Params | undefined = this.spaceMapper.toDto(query);
    return this.spacesApi.listSpaces(params).pipe(
      map(spacePageDto => {
        return this.spaceMapper.toDomainPage(spacePageDto);
      }),
    );
  }

  getSpace(id: string): Observable<Space> {
    return this.spacesApi
      .getSpace({ id: id })
      .pipe(map(spaceDto => this.spaceMapper.toDomain(spaceDto)));
  }
}
