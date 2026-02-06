/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { LabelsApi } from '../../api/generated/services';
import { LabelMapper } from '../../api/mappers/label/label.mapper';
import { ListLabels$Params } from '../../api/generated/fn/labels/list-labels';
import { ListLabelsQuery } from '../../../shared/model/label/list-labels-query';
import { Page } from '../../../shared/model/page';
import { LabelSummary } from '../../../shared/model/label/label-summary';
import { Label } from '../../../shared/model/label/label';

@Injectable({
  providedIn: 'root',
})
export class LabelsService {
  // FIXME [maintainability] hardcoded value. Is there a way to include it in the OpenAPI spec?
  public static readonly maxLabelsInSpace = 20;
  private readonly labelsApi = inject(LabelsApi);
  private readonly labelMapper = inject(LabelMapper);

  listLabels(query?: ListLabelsQuery): Observable<Page<LabelSummary>> {
    const params: ListLabels$Params | undefined = this.labelMapper.toDto(query);
    return this.labelsApi.listLabels(params).pipe(
      map(labelsPageDto => {
        return this.labelMapper.toDomainPage(labelsPageDto);
      }),
    );
  }

  getLabel(id: string): Observable<Label> {
    return this.labelsApi
      .getLabel({ id: id })
      .pipe(map(labelDto => this.labelMapper.toDomain(labelDto)));
  }
}
