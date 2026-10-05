/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { listLabels, ListLabels$Params } from '../../generated/fn/labels/list-labels';
import { LabelListQuery } from './query/label-list-query';
import { Page } from '../../../types/page';
import { Label } from '../../../types/domain/label/label';
import { LabelCreationCommand } from './command/label-creation-command';
import { createLabel, CreateLabel$Params } from '../../generated/fn/labels/create-label';
import { LabelUpdateCommand } from './command/label-update-command';
import { updateLabel, UpdateLabel$Params } from '../../generated/fn/labels/update-label';
import { LabelFetchQuery } from './query/label-fetch-query';
import { getLabel, GetLabel$Params } from '../../generated/fn/labels/get-label';
import openApiSpec from '../../../../../../shared/openapi/openapi.json';
import { LabelFetchOptions } from './query/label-fetch-options';
import { LabelCapabilities } from '../../../types/domain/label/label-capabilities';
import { Api } from '../../generated/api';
import {
  toDomainLabel,
  toDomainLabelCapabilities,
  toDomainLabelPage,
  toLabelCreationDto,
  toLabelFetchDto,
  toLabelListDto,
  toLabelUpdateDto,
} from '../../mappers/label-mapping';
import { deleteLabel, getLabelCapabilities } from '../../generated/functions';

@Injectable({
  providedIn: 'root',
})
export class LabelService {
  // FIXME [performance] [before-prod] importing the whole OpenAPI spec causes an unacceptable
  //  increase in bundle size
  public static readonly nameMaxLength =
    openApiSpec.components.schemas.Label.properties.name.maxLength;
  public static readonly descriptionMaxLength =
    openApiSpec.components.schemas.Label.properties.description.maxLength;
  private readonly api = inject(Api);

  createLabel(
    creationCmd: LabelCreationCommand,
    fetchOptions?: LabelFetchOptions,
  ): Observable<Label> {
    const params: CreateLabel$Params = toLabelCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createLabel, params).pipe(map(toDomainLabel));
  }

  updateLabel(id: string, updateCmd: LabelUpdateCommand): Observable<Label> {
    const params: UpdateLabel$Params = toLabelUpdateDto(id, updateCmd);
    return this.api.invoke(updateLabel, params).pipe(map(toDomainLabel));
  }

  deleteLabel(id: string): Observable<void> {
    return this.api.invoke(deleteLabel, { id: id });
  }

  getCapabilities(id: string): Observable<LabelCapabilities> {
    return this.api.invoke(getLabelCapabilities, { id }).pipe(map(toDomainLabelCapabilities));
  }

  getLabel(fetchQuery: LabelFetchQuery): Observable<Label> {
    const params: GetLabel$Params = toLabelFetchDto(fetchQuery);
    return this.api.invoke(getLabel, params).pipe(map(toDomainLabel));
  }

  listLabels(listQuery?: LabelListQuery): Observable<Page<Label>> {
    const params: ListLabels$Params | undefined = toLabelListDto(listQuery);
    return this.api.invoke(listLabels, params).pipe(map(toDomainLabelPage));
  }
}
