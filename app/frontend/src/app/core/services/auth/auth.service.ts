/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { effect, inject, Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';
import {
  KEYCLOAK_EVENT_SIGNAL,
  KeycloakEventType,
  ReadyArgs,
  typeEventArgs,
} from 'keycloak-angular';
import { firstValueFrom } from 'rxjs';
import { UsersService } from '../users/users.service';
import { User } from '../../../shared/model/user/User';
import { UserRole } from '../../../shared/model/user/user-role';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly _authenticated = signal(false);
  private readonly _roles = signal(new Set<UserRole>([UserRole.Anonymous]));
  private readonly _user = signal<User | undefined>(undefined);
  private readonly keycloak = inject(Keycloak);
  private readonly usersService = inject(UsersService);
  readonly authenticated = this._authenticated.asReadonly();
  readonly roles = this._roles.asReadonly();
  readonly user = this._user.asReadonly();

  constructor() {
    const keycloakSignal = inject(KEYCLOAK_EVENT_SIGNAL);

    // FIXME [style] is using 'computed()' preferred here?
    effect(() => {
      const keycloakEvent = keycloakSignal();
      if (keycloakEvent.type === KeycloakEventType.Ready) {
        this._authenticated.set(typeEventArgs<ReadyArgs>(keycloakEvent.args));
      }
      if (keycloakEvent.type === KeycloakEventType.AuthSuccess) {
        this._authenticated.set(true);
      }
      if (keycloakEvent.type === KeycloakEventType.AuthLogout) {
        this._authenticated.set(false);
      }
    });

    // FIXME [style] is using 'computed()' preferred here?
    effect(() => {
      if (this._authenticated()) {
        const userId = this.keycloak.subject ?? '';
        firstValueFrom(this.usersService.getUser(userId)).then(user => {
          this._user.set(user);
        });
        this._roles.set(new Set(this.mapKeycloakRoles(this.keycloak.realmAccess?.roles ?? [])));
      } else {
        this._user.set(undefined);
        this._roles.set(new Set([UserRole.Anonymous]));
      }
    });
  }

  goToAccountManagement() {
    if (this._authenticated()) this.keycloak.accountManagement();
  }

  hasAnyRole(roles: UserRole[]): boolean {
    return roles.some((role: UserRole) => this._roles().has(role));
  }

  async login() {
    this.keycloak.login();
  }

  async logout(redirectUri: string) {
    this.keycloak.logout({ redirectUri });
  }

  private mapKeycloakRoles(kcRoles: string[]): UserRole[] {
    const validRoles = Object.values(UserRole);
    const grantedRoles: UserRole[] = [];
    for (const kcRole of kcRoles) {
      const validRole = validRoles.find(r => r.toLowerCase() === kcRole);
      if (validRole) {
        grantedRoles.push(validRole);
      }
    }
    return grantedRoles;
  }
}
