/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import {
  ActivatedRouteSnapshot,
  CanActivateFn,
  RouterStateSnapshot,
  UrlTree,
} from '@angular/router';
import { inject } from '@angular/core';
import { AuthGuardData, createAuthGuard } from 'keycloak-angular';
import { AuthService } from '../services/auth/auth.service';

const isAccessAllowed = async (
  route: ActivatedRouteSnapshot,
  _: RouterStateSnapshot,
  authData: AuthGuardData,
): Promise<boolean | UrlTree> => {
  const { authenticated, grantedRoles } = authData;
  if (!authenticated) {
    await inject(AuthService).login();
  }
  const roles = authenticated ? grantedRoles.realmRoles : [];

  const allowedRoles = route.data['roles'] || [];

  return hasAtLeastOneAllowedRole(roles, allowedRoles);
};

function hasAtLeastOneAllowedRole(realmRoles: string[], allowedRoles: string[]): boolean {
  if (allowedRoles.length === 0) return false;
  const normalizedRealmRoles = new Set(realmRoles.map(realmRole => realmRole.toLowerCase()));
  return allowedRoles.some((role: string) => normalizedRealmRoles.has(role.toLowerCase()));
}

export const roleGuard = createAuthGuard<CanActivateFn>(isAccessAllowed);
