/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { ResolveFn } from '@angular/router';
import { inject } from '@angular/core';
import { UsersService } from '../../../core/services/users/users.service';
import { Page } from '../../../shared/model/page';
import { UserSummary } from '../../../shared/model/user/user-summary';
import { UserRole } from '../../../shared/model/user/user-role';

export const professorsResolver: ResolveFn<Page<UserSummary>> = () => {
  const usersService = inject(UsersService);
  return usersService.listUsers({ role: UserRole.Professor });
};
