/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject } from '@angular/core';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth/auth.service';
import { AvatarModule } from 'primeng/avatar';
import { ButtonModule } from 'primeng/button';
import { DrawerModule } from 'primeng/drawer';
import { RippleModule } from 'primeng/ripple';
import { StyleClassModule } from 'primeng/styleclass';
import { LayoutService } from '../../../core/services/layout/layout.service';
import { RoleService } from '../../../core/services/auth/roles/role.service';

import { BadgeModule } from 'primeng/badge';
import { MenuModule } from 'primeng/menu';
import { UserAvatarComponent } from '../../../shared/components/util/user-avatar/user-avatar.component';
import { MaterialSymbol } from '../../../types/material-symbol';
import { NavigationService } from '../../../core/services/navigation/navigation.service';

@Component({
  selector: 'app-drawer',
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
  templateUrl: './drawer.component.html',
  styleUrl: './drawer.component.css',
})
export class DrawerComponent {
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly items = inject(NavigationService).navigationItems;
  private readonly layoutService = inject(LayoutService);
  protected readonly visible = computed(() => this.layoutService.sidebarVisible());
  private readonly rolesService = inject(RoleService);
  protected readonly authenticated = computed(() => !this.rolesService.isAnon());
  private readonly authService = inject(AuthService);
  protected readonly user = computed(() => this.authService.user());

  getAccountManagementUrl(): string | undefined {
    return this.authService.getAccountManagementUrl();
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
