/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import {
  listSpaceMembers,
  ListSpaceMembers$Params,
} from '../../generated/fn/space-members/list-space-members';
import { map, Observable } from 'rxjs';
import {
  createSpaceMember,
  CreateSpaceMember$Params,
} from '../../generated/fn/space-members/create-space-member';
import { SpaceMemberCreationCommand } from './command/space-member-creation-command';
import { SpaceMember } from '../../../types/domain/space-member/space-member';
import { Page } from '../../../types/page';
import { SpaceMemberListQuery } from './query/space-member-list-query';
import { SpaceMemberFetchOptions } from './query/space-member-fetch-options';
import { Api } from '../../generated/api';
import {
  toDomainSpaceMember,
  toDomainSpaceMemberPage,
  toSpaceMemberCreationDto,
  toSpaceMemberListDto,
} from '../../mappers/space-member-mapping';

@Injectable({
  providedIn: 'root',
})
export class SpaceMemberService {
  private readonly api = inject(Api);

  createSpaceMember(
    creationCmd: SpaceMemberCreationCommand,
    fetchOptions?: SpaceMemberFetchOptions,
  ): Observable<SpaceMember> {
    const params: CreateSpaceMember$Params = toSpaceMemberCreationDto(creationCmd, fetchOptions);
    return this.api.invoke(createSpaceMember, params).pipe(map(toDomainSpaceMember));
  }

  listSpaceMembers(listQuery: SpaceMemberListQuery): Observable<Page<SpaceMember>> {
    const params: ListSpaceMembers$Params | undefined = toSpaceMemberListDto(listQuery);
    return this.api.invoke(listSpaceMembers, params).pipe(map(toDomainSpaceMemberPage));
  }
}
