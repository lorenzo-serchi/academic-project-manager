/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Injectable } from '@angular/core';
import { UserRoleDto } from '../../generated/models/user-role-dto';
import { UserRole } from '../../../../shared/model/user/user-role';

@Injectable({
  providedIn: 'root',
})
export class UserRoleMapper {
  toDomain(userRoleDto: UserRoleDto): UserRole {
    switch (userRoleDto) {
      case UserRoleDto.Admin:
        return UserRole.Admin;
      case UserRoleDto.Professor:
        return UserRole.Professor;
      case UserRoleDto.Student:
        return UserRole.Student;
    }
  }

  toDto(userRole: UserRole | undefined): UserRoleDto | undefined {
    switch (userRole) {
      case UserRole.Admin:
        return UserRoleDto.Admin;
      case UserRole.Professor:
        return UserRoleDto.Professor;
      case UserRole.Student:
        return UserRoleDto.Student;
      case UserRole.Anonymous:
        return undefined;
      case undefined:
        return undefined;
    }
  }
}
