/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import {
  ActivatedRouteSnapshot,
  CanActivateFn,
  Router,
  RouterStateSnapshot,
  UrlTree,
} from '@angular/router';
import { inject } from '@angular/core';
import { AuthGuardData, createAuthGuard } from 'keycloak-angular';
import { UserRole } from '../../shared/model/user/user-role';

const isAccessAllowed = async (
  route: ActivatedRouteSnapshot,
  _: RouterStateSnapshot,
  authData: AuthGuardData,
): Promise<boolean | UrlTree> => {
  const { authenticated, grantedRoles } = authData;
  const roles = authenticated ? grantedRoles.realmRoles : [UserRole.Anonymous];

  const allowedRoles = route.data['roles'] || [];

  if (hasAtLeastOneAllowedRole(roles, allowedRoles)) {
    return true;
  }

  return inject(Router).createUrlTree(['/forbidden']);
};

function hasAtLeastOneAllowedRole(realmRoles: string[], allowedRoles: string[]): boolean {
  if (allowedRoles.length === 0) return false;
  const normalizedRealmRoles = new Set(realmRoles.map(realmRole => realmRole.toLowerCase()));
  return allowedRoles.some((role: string) => normalizedRealmRoles.has(role.toLowerCase()));
}

export const roleGuard = createAuthGuard<CanActivateFn>(isAccessAllowed);
