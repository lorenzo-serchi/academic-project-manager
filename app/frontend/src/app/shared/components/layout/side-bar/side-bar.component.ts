/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject } from '@angular/core';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../../../core/services/auth/auth.service';
import { AvatarModule } from 'primeng/avatar';
import { ButtonModule } from 'primeng/button';
import { DrawerModule } from 'primeng/drawer';
import { RippleModule } from 'primeng/ripple';
import { StyleClassModule } from 'primeng/styleclass';
import { LayoutService } from '../layout.service';
import { PrimeIcons } from 'primeng/api';
import { RolesService } from '../../../../core/services/roles/roles.service';

import { BadgeModule } from 'primeng/badge';
import { MenuModule } from 'primeng/menu';
import { UserAvatarComponent } from '../../user-avatar/user-avatar.component';

@Component({
  selector: 'app-side-bar',
  imports: [
    RouterModule,
    DrawerModule,
    ButtonModule,
    AvatarModule,
    StyleClassModule,
    RippleModule,
    MenuModule,
    BadgeModule,
    UserAvatarComponent,
  ],
  templateUrl: './side-bar.component.html',
  styleUrl: './side-bar.component.css',
})
export class SideBarComponent {
  private readonly layoutService = inject(LayoutService);
  private readonly rolesService = inject(RolesService);
  private readonly authService = inject(AuthService);
  readonly authenticated = computed(() => !this.rolesService.isAnon());
  readonly user = computed(() => this.authService.user());
  readonly visible = computed(() => this.layoutService.sidebarVisible());
  //FIXME [maintainability] duplicated authz logic (both here and in app.routes)
  readonly items = computed(() => [
    ...(this.rolesService.isAnon()
      ? []
      : [
          {
            label: 'Dashboard',
            icon: PrimeIcons.HOME,
            routerLink: 'dashboard',
          },
        ]),
    {
      label: 'Spaces',
      icon: PrimeIcons.TH_LARGE,
      routerLink: (() => {
        if (this.rolesService.isStudent() || this.rolesService.isProfessor()) {
          return 'spaces';
        } else {
          return 'spaces/explore';
        }
      })(),
    },
    ...(this.rolesService.isProfessor()
      ? [
          {
            label: 'Projects',
            routerLink: 'projects',
            icon: PrimeIcons.PENCIL,
          },
        ]
      : []),
  ]);

  goToAccountManagement() {
    this.authService.goToAccountManagement();
  }

  goToLogin() {
    this.authService.login();
  }

  changeSidebarVisibility(visibility: boolean) {
    this.layoutService.changeSidebarVisibility(visibility);
  }

  hideSidebar() {
    this.layoutService.hideSidebar();
  }
}
