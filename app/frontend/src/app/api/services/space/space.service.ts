/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { listSpaces, ListSpaces$Params } from '../../generated/fn/spaces/list-spaces';
import { map, Observable } from 'rxjs';
import { SpaceListQuery } from './query/space-list-query';
import { Space } from '../../../types/domain/space/space';
import { SpaceCreationCommand } from './command/space-creation-command';
import { createSpace, CreateSpace$Params } from '../../generated/fn/spaces/create-space';
import { SpaceUpdateCommand } from './command/space-update-command';
import { updateSpace, UpdateSpace$Params } from '../../generated/fn/spaces/update-space';
import openApiSpec from '../../../../../../shared/openapi/openapi.json';
import { SpaceFetchOptions } from './query/space-fetch-options';
import { SpaceFetchQuery } from './query/space-fetch-query';
import {
  getSpace,
  GetSpace$Params,
  getSpaceCapabilities,
  GetSpaceCapabilities$Params,
} from '../../generated/functions';
import { Spaces } from '../../../types/domain/space/spaces';
import { SpaceCapabilitiesFetchQuery } from './query/space-capabilities-fetch-query';
import { Api } from '../../generated/api';
import {
  toDomainSpace,
  toDomainSpaceCapabilities,
  toDomainSpacePage,
  toSpaceCreationDto,
  toSpaceFetchCapabilitiesDto,
  toSpaceFetchDto,
  toSpaceListDto,
  toSpaceUpdateDto,
} from '../../mappers/space-mapping';

@Injectable({
  providedIn: 'root',
})
export class SpaceService {
  // FIXME [performance] [before-prod] importing the whole OpenAPI spec causes an unacceptable
  //  increase in bundle size
  public static readonly nameMaxLength =
    openApiSpec.components.schemas.SpaceCreation.properties.name.maxLength;
  public static readonly descriptionMaxLength =
    openApiSpec.components.schemas.SpaceCreation.properties.description.maxLength;
  private readonly api = inject(Api);

  createSpace(
    creationCmd: SpaceCreationCommand,
    fetchOptions?: SpaceFetchOptions,
  ): Observable<Space> {
    const params: CreateSpace$Params = toSpaceCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createSpace, params).pipe(map(toDomainSpace));
  }

  updateSpace(
    id: string,
    updateCmd: SpaceUpdateCommand,
    fetchOptions?: SpaceFetchOptions,
  ): Observable<Space> {
    const params: UpdateSpace$Params = toSpaceUpdateDto(id, updateCmd, fetchOptions);
    return this.api.invoke(updateSpace, params).pipe(map(toDomainSpace));
  }

  listSpaces(listQuery?: SpaceListQuery): Observable<Spaces> {
    const params: ListSpaces$Params | undefined = toSpaceListDto(listQuery);
    return this.api.invoke(listSpaces, params).pipe(map(toDomainSpacePage));
  }

  // TODO [maintainability] make the 'Space' interface 'dynamic', by requiring its properties
  //  corresponding to the requested ones (e.g., if 'fieldsToInclude' has 'membership', then
  //  Space.membership should be a required property.
  getSpace(fetchQuery: SpaceFetchQuery): Observable<Space> {
    const params: GetSpace$Params = toSpaceFetchDto(fetchQuery);
    return this.api.invoke(getSpace, params).pipe(map(toDomainSpace));
  }

  getCapabilities(capabilitiesFetchQuery: SpaceCapabilitiesFetchQuery) {
    const params: GetSpaceCapabilities$Params = toSpaceFetchCapabilitiesDto(capabilitiesFetchQuery);
    return this.api.invoke(getSpaceCapabilities, params).pipe(map(toDomainSpaceCapabilities));
  }
}
