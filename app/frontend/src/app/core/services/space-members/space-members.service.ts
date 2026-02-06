/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { SpaceMembersApi } from '../../api/generated/services';
import { ListSpaceMembers$Params } from '../../api/generated/fn/space-members/list-space-members';
import { map, Observable } from 'rxjs';
import { SpaceMemberMapper } from '../../api/mappers/space-member/space-member.mapper';
import { CreateSpaceMember$Params } from '../../api/generated/fn/space-members/create-space-member';
import { JoinSpaceRequest } from '../../../shared/model/space-member/join-space-request';
import { SpaceMember } from '../../../shared/model/space-member/space-member';
import { Page } from '../../../shared/model/page';
import { ListSpaceMembersQuery } from '../../../shared/model/space-member/list-space-members-query';

@Injectable({
  providedIn: 'root',
})
export class SpaceMembersService {
  private readonly spaceMembersApi = inject(SpaceMembersApi);
  private readonly spaceMemberMapper = inject(SpaceMemberMapper);

  joinSpace(request: JoinSpaceRequest): Observable<SpaceMember> {
    const params: CreateSpaceMember$Params = this.spaceMemberMapper.toCreationDto(request);
    return this.spaceMembersApi.createSpaceMember(params).pipe(
      map(spaceMemberDto => {
        return this.spaceMemberMapper.toDomain(spaceMemberDto);
      }),
    );
  }

  listSpaceMembers(query: ListSpaceMembersQuery): Observable<Page<SpaceMember>> {
    const params: ListSpaceMembers$Params | undefined =
      this.spaceMemberMapper.toListQueryDto(query);
    return this.spaceMembersApi.listSpaceMembers(params).pipe(
      map(spaceMembersPageDto => {
        return this.spaceMemberMapper.toDomainPage(spaceMembersPageDto);
      }),
    );
  }
}
