/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { UsersApi } from '../../api/generated/services';
import { ListUsers$Params } from '../../api/generated/fn/users/list-users';
import { UserMapper } from '../../api/mappers/user/user.mapper';
import { ListUsersQuery } from '../../../shared/model/user/list-users-query';
import { UserSummary } from '../../../shared/model/user/user-summary';
import { Page } from '../../../shared/model/page';
import { User } from '../../../shared/model/user/User';

@Injectable({
  providedIn: 'root',
})
export class UsersService {
  private readonly usersApi = inject(UsersApi);
  private readonly userMapper = inject(UserMapper);

  listUsers(query?: ListUsersQuery): Observable<Page<UserSummary>> {
    const params: ListUsers$Params | undefined = this.userMapper.toDto(query);
    return this.usersApi.listUsers(params).pipe(
      map(userPageDto => {
        return this.userMapper.toDomainPage(userPageDto);
      }),
    );
  }

  getUser(id: string): Observable<User> {
    return this.usersApi.getUser({ id: id }).pipe(
      map(userDto => {
        return this.userMapper.toDomain(userDto);
      }),
    );
  }
}
