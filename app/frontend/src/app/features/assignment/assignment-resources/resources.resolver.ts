import { ResolveFn } from '@angular/router';
import { inject } from '@angular/core';
import { ResourcesService } from '../../../core/services/resources/resources.service';
import { Page } from '../../../shared/model/page';
import { ResourceSummary } from '../../../shared/model/resource/resource-summary';

export const resourcesResolver: ResolveFn<Page<ResourceSummary>> = route => {
  const resourcesService = inject(ResourcesService);
  // FIXME: find a more robust way to handle 'null'
  // FIXME: better way to pass down the assignment identifier...
  const assignment_id = route.parent?.parent?.paramMap.get('id') ?? '';
  const rawPath = route.url.map(s => s.path).join('/');
  const path = rawPath === '' ? '/' : rawPath;
  return resourcesService.listResources({
    assignment_in: [assignment_id],
    path: path,
  });
};
