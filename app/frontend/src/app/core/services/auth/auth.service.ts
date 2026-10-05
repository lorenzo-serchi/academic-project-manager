/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { computed, effect, inject, Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';
import {
  KEYCLOAK_EVENT_SIGNAL,
  KeycloakEventType,
  ReadyArgs,
  typeEventArgs,
} from 'keycloak-angular';
import { firstValueFrom } from 'rxjs';
import { User } from '../../../types/domain/user/user';
import { UserRole } from '../../../types/domain/user/user-role';
import { UserService } from '../../../api/services/user/user.service';
import { UserFetchOptionalField } from '../../../api/services/user/query/user-fetch-optional-field';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly _authenticated = signal(false);
  readonly authenticated = this._authenticated.asReadonly();
  private readonly _roles = signal(new Set<UserRole>());
  readonly roles = this._roles.asReadonly();
  private readonly _user = signal<User | undefined>(undefined);
  readonly user = this._user.asReadonly();
  private readonly keycloak = inject(Keycloak);
  readonly accountManagementUrl = computed(() =>
    this._authenticated() ? this.keycloak.createAccountUrl() : undefined,
  );
  private readonly userService = inject(UserService);

  constructor() {
    const keycloakSignal = inject(KEYCLOAK_EVENT_SIGNAL);

    // FIXME [code-style] is using 'computed()' preferred here?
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

    // FIXME [code-style] is using 'computed()' preferred here?
    effect(() => {
      if (this._authenticated()) {
        const userId = this.keycloak.subject ?? '';
        firstValueFrom(
          this.userService.getUser({
            id: userId,
            fetchOptions: {
              fieldsToInclude: [UserFetchOptionalField.Capabilities],
            },
          }),
        ).then(user => {
          this._user.set(user);
        });
        this._roles.set(new Set(this.mapKeycloakRoles(this.keycloak.realmAccess?.roles ?? [])));
      } else {
        this._user.set(undefined);
      }
    });
  }

  public createLoginUrl(): Promise<string> {
    return this.keycloak.createLoginUrl();
  }

  public createSignupUrl(): Promise<string> {
    return this.keycloak.createRegisterUrl();
  }

  getAccountManagementUrl(): string | undefined {
    return this.accountManagementUrl();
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
