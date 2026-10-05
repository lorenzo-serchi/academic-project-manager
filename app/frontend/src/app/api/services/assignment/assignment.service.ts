/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { Assignment } from '../../../types/domain/assignment/assignment';
import { Page } from '../../../types/page';
import {
  listAssignments,
  ListAssignments$Params,
} from '../../generated/fn/assignments/list-assignments';
import { AssignmentListQuery } from './query/assignment-list-query';
import { AssignmentFetchQuery } from './query/assignment-fetch-query';
import { getAssignment, GetAssignment$Params } from '../../generated/functions';
import {
  toAssignmentFetchDto,
  toAssignmentListDto,
  toDomainAssignment,
  toDomainAssignmentPage,
} from '../../mappers/assignment-mapping';
import { Api } from '../../generated/api';

@Injectable({
  providedIn: 'root',
})
export class AssignmentService {
  private readonly api = inject(Api);

  getAssignment(fetchQuery: AssignmentFetchQuery): Observable<Assignment> {
    const params: GetAssignment$Params = toAssignmentFetchDto(fetchQuery);
    return this.api.invoke(getAssignment, params).pipe(map(toDomainAssignment));
  }

  listAssignments(listQuery?: AssignmentListQuery): Observable<Page<Assignment>> {
    const params: ListAssignments$Params | undefined = toAssignmentListDto(listQuery);
    return this.api.invoke(listAssignments, params).pipe(map(toDomainAssignmentPage));
  }
}
