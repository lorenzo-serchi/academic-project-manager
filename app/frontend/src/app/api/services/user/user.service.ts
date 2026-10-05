/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { listUsers, ListUsers$Params } from '../../generated/fn/users/list-users';
import { UserListQuery } from './query/user-list-query';
import { Page } from '../../../types/page';
import { User } from '../../../types/domain/user/user';
import { getUser, GetUser$Params } from '../../generated/functions';
import { UserFetchQuery } from './query/user-fetch-query';
import { Api } from '../../generated/api';
import {
  toDomainUser,
  toDomainUserPage,
  toUserFetchDto,
  toUserListDto,
} from '../../mappers/user-mapping';

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private readonly api = inject(Api);

  listUsers(listQuery?: UserListQuery): Observable<Page<User>> {
    const params: ListUsers$Params | undefined = toUserListDto(listQuery);
    return this.api.invoke(listUsers, params).pipe(map(toDomainUserPage));
  }

  getUser(fetchQuery: UserFetchQuery): Observable<User> {
    const params: GetUser$Params = toUserFetchDto(fetchQuery);
    return this.api.invoke(getUser, params).pipe(map(toDomainUser));
  }
}
