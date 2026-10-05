import { computed, inject, Injectable } from '@angular/core';
import { MaterialSymbol } from '../../../types/material-symbol';
import { RoleService } from '../auth/roles/role.service';
import { MenuItem } from 'primeng/api';

@Injectable({
  providedIn: 'root',
})
export class NavigationService {
  protected readonly rolesService = inject(RoleService);
  public navigationItems = computed<MenuItem[]>(() => {
    //FIXME [maintainability] duplicated AuthZ logic (both here and in app.routes)
    return [
      ...(this.rolesService.isAnon()
        ? []
        : [
            {
              label: 'Dashboard',
              icon: MaterialSymbol.Home,
              routerLink: '/dashboard',
            },
          ]),
      {
        label: 'Spaces',
        icon: MaterialSymbol.Dashboard,
        routerLink: (() => {
          if (this.rolesService.isStudent() || this.rolesService.isProfessor()) {
            return '/spaces';
          } else {
            return '/spaces/explore';
          }
        })(),
      },
      ...(this.rolesService.isStudent() || this.rolesService.isProfessor()
        ? [
            {
              label: 'Assignments',
              icon: MaterialSymbol.Assignment,
              routerLink: '/assignments',
            },
          ]
        : []),
      ...(this.rolesService.isProfessor()
        ? [
            {
              label: 'Projects',
              routerLink: '/projects',
              icon: MaterialSymbol.BusinessCenter,
            },
          ]
        : []),
    ];
  });
}
