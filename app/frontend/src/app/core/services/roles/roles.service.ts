/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { computed, inject, Injectable, Signal } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { UserRole } from '../../../shared/model/user/user-role';

@Injectable({
  providedIn: 'root',
})
export class RolesService {
  private readonly roles: Signal<Set<UserRole>>;
  private readonly authService = inject(AuthService);

  constructor() {
    this.roles = computed(() => this.authService.roles());
  }

  public hasAny(roles: Set<UserRole>): boolean {
    for (const r of roles) if (this.roles().has(r)) return true;
    return false;
  }

  hasRole(role: UserRole) {
    return this.hasAny(new Set([role]));
  }

  isAnon(): boolean {
    return !this.authService.authenticated();
  }

  isStudent(): boolean {
    return this.hasAll(new Set([UserRole.Student]));
  }

  isProfessor(): boolean {
    return this.hasAll(new Set([UserRole.Professor]));
  }

  isAdmin(): boolean {
    return this.hasAll(new Set([UserRole.Admin]));
  }

  private hasAll(roles: Set<UserRole>): boolean {
    for (const r of roles) if (!this.roles().has(r)) return false;
    return true;
  }

  private isOnly(roles: Set<UserRole>) {
    if (this.roles().size !== roles.size) return false;
    return this.hasAll(roles);
  }
}
