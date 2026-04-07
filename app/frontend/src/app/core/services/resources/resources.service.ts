import { inject, Injectable } from '@angular/core';
import { ResourcesApi } from '../../api/generated/services';
import { ResourceMapper } from '../../api/mappers/resource/resource.mapper';
import { map, Observable } from 'rxjs';
import { Page } from '../../../shared/model/page';
import { ResourceSummary } from '../../../shared/model/resource/resource-summary';
import { ListResources$Params } from '../../api/generated/fn/resources/list-resources';
import { ListResourcesQuery } from '../../../shared/model/resource/list-resources-query';
import { Resource } from '../../../shared/model/resource/resource';

@Injectable({
  providedIn: 'root',
})
export class ResourcesService {
  private readonly resourcesApi = inject(ResourcesApi);
  private readonly resourceMapper = inject(ResourceMapper);

  uploadFile(
    blob: Blob,
    assignmentId: string,
    fileName: string,
    parentFolderId: string | undefined,
  ): Observable<Resource> {
    return this.resourcesApi
      .createResource({
        body: {
          data: blob,
          metadata: {
            assignmentId: assignmentId,
            parentFolderId: parentFolderId,
            resourceName: fileName,
          },
        },
      })
      .pipe(map(resourceDto => this.resourceMapper.toDomain(resourceDto)));
  }

  downloadFile(id: string): Observable<Blob> {
    return this.resourcesApi.downloadFile({ id: id });
  }

  listResources(query?: ListResourcesQuery): Observable<Page<ResourceSummary>> {
    const params: ListResources$Params | undefined = this.resourceMapper.toDto(query);
    return this.resourcesApi.listResources(params).pipe(
      map(resourcePageDto => {
        return this.resourceMapper.toDomainPage(resourcePageDto);
      }),
    );
  }
}
