/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { Page } from '../../../types/page';
import { listResources, ListResources$Params } from '../../generated/fn/resources/list-resources';
import { ResourceListQuery } from './query/resource-list-query';
import { Resource } from '../../../types/domain/resource/resource';
import { ResourceFetchQuery } from './query/resource-fetch-query';
import { getResource, GetResource$Params } from '../../generated/fn/resources/get-resource';
import { ResourceUpdateCommand } from './command/resource-update-command';
import {
  updateResource,
  UpdateResource$Params,
} from '../../generated/fn/resources/update-resource';
import openApiSpec from '../../../../../../shared/openapi/openapi.json';
import { ResourceCapabilities } from '../../../types/domain/resource/resource-capabilities';
import { ResourceCreationCommand } from './command/resource-creation-command';
import {
  addLabelToResource,
  createResource,
  CreateResource$Params,
  deleteResource,
  downloadFile,
  getResourceCapabilities,
  removeLabelFromResource,
} from '../../generated/functions';
import { ResourceFetchOptions } from './query/resource-fetch-options';
import { Api } from '../../generated/api';
import {
  toDomainResource,
  toDomainResourceCapabilities,
  toDomainResourcePage,
  toResourceCreationDto,
  toResourceFetchDto,
  toResourceListDto,
  toResourceUpdateDto,
} from '../../mappers/resource-mapping';

@Injectable({
  providedIn: 'root',
})
export class ResourceService {
  // FIXME [performance] [before-prod] importing the whole OpenAPI spec causes an unacceptable
  //  increase in bundle size
  public static readonly uploadMaxSize = openApiSpec['x-max-form-attribute-size'];
  public static readonly nameMaxLength =
    openApiSpec.components.schemas.ResourceMetadata.properties.resourceName.maxLength;
  private readonly api = inject(Api);

  createResource(
    creationCmd: ResourceCreationCommand,
    fetchOptions?: ResourceFetchOptions,
  ): Observable<Resource> {
    const params: CreateResource$Params = toResourceCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createResource, params).pipe(map(toDomainResource));
  }

  updateResource(
    resourceId: string,
    updateCmd: ResourceUpdateCommand,
    fetchOptions?: ResourceFetchOptions,
  ): Observable<Resource> {
    const params: UpdateResource$Params = toResourceUpdateDto(resourceId, updateCmd, fetchOptions);
    return this.api.invoke(updateResource, params).pipe(map(toDomainResource));
  }

  addLabelToResource(resourceId: string, labelId: string): Observable<void> {
    return this.api.invoke(addLabelToResource, { id: resourceId, body: { labelId: labelId } });
  }

  removeLabelFromResource(resourceId: string, labelId: string): Observable<void> {
    return this.api.invoke(removeLabelFromResource, { resourceId: resourceId, labelId: labelId });
  }

  deleteResource(id: string): Observable<void> {
    return this.api.invoke(deleteResource, { id: id });
  }

  getResource(fetchQuery: ResourceFetchQuery): Observable<Resource> {
    const params: GetResource$Params = toResourceFetchDto(fetchQuery);
    return this.api.invoke(getResource, params).pipe(map(toDomainResource));
  }

  downloadFile(id: string): Observable<Blob> {
    return this.api.invoke(downloadFile, { id: id });
  }

  getCapabilities(id: string): Observable<ResourceCapabilities> {
    return this.api.invoke(getResourceCapabilities, { id }).pipe(map(toDomainResourceCapabilities));
  }

  listResources(listQuery?: ResourceListQuery): Observable<Page<Resource>> {
    const params: ListResources$Params | undefined = toResourceListDto(listQuery);
    return this.api.invoke(listResources, params).pipe(map(toDomainResourcePage));
  }
}
