/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, effect, inject } from '@angular/core';
import { ButtonModule } from 'primeng/button';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { SplitButtonModule } from 'primeng/splitbutton';
import { ToolbarModule } from 'primeng/toolbar';
import { LayoutService } from '../../../core/services/layout/layout.service';
import { AuthService } from '../../../core/services/auth/auth.service';
import { AvatarModule } from 'primeng/avatar';
import { MenuModule } from 'primeng/menu';
import { OverlayBadgeModule } from 'primeng/overlaybadge';
import { ThemeService } from '../../../core/services/theme/theme.service';
import { MaterialSymbol } from '../../../types/material-symbol';
import { NotificationMenuComponent } from './notification-menu/notification-menu.component';
import { UserAvatarComponent } from '../../../shared/components/util/user-avatar/user-avatar.component';
import { MenuComponent } from '../../../shared/components/util/menu/menu.component';
import { MenuItem } from 'primeng/api';
import { Menubar } from 'primeng/menubar';
import { NavigationService } from '../../../core/services/navigation/navigation.service';
import { Ripple } from 'primeng/ripple';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { MenubarDesignTokens } from '@primeuix/themes/types/menubar';
import { dt } from '../../../types/design-tokens';
import { ConfiguratorComponent } from '../../../shared/components/util/app-configurator/configurator.component';
import { Popover } from 'primeng/popover';

@Component({
  selector: 'app-top-bar',
  imports: [
    ToolbarModule,
    ButtonModule,
    IconFieldModule,
    InputIconModule,
    SplitButtonModule,
    AvatarModule,
    MenuModule,
    OverlayBadgeModule,
    NotificationMenuComponent,
    UserAvatarComponent,
    MenuComponent,
    Menubar,
    Ripple,
    RouterLink,
    RouterLinkActive,
    Popover,
    ConfiguratorComponent,
  ],
  templateUrl: './top-bar.component.html',
  styleUrl: './top-bar.component.css',
})
export class TopBarComponent {
  protected readonly MaterialSymbol = MaterialSymbol;
  // account
  protected accountMenuItems: MenuItem[] = [];
  protected readonly user = inject(AuthService).user;
  // navigation
  protected readonly navigationItems = inject(NavigationService).navigationItems;
  private readonly layoutService = inject(LayoutService);
  protected readonly smallerThanLaptop = this.layoutService.smallerThanLaptop;
  protected readonly largerThanLaptop = this.layoutService.largerThanLaptop;
  private readonly themeService = inject(ThemeService);
  // appearance
  protected appearancePreference = this.themeService.appearancePreference;
  protected readonly appearancePreferenceOptions: MenuItem[] = [
    {
      label: 'Light',
      icon: MaterialSymbol.LightMode,
      command: () => this.themeService.setAppearancePreference('light'),
    },
    {
      label: 'Dark',
      icon: MaterialSymbol.DarkMode,
      command: () => this.themeService.setAppearancePreference('dark'),
    },
    {
      label: 'System',
      icon: MaterialSymbol.LightModeAuto,
      command: () => this.themeService.setAppearancePreference('system'),
    },
  ];
  private readonly authService = inject(AuthService);
  private readonly backgroundColor = dt.semantic.primary.color600;
  private readonly textColor = dt.semantic.primary.contrast;
  private readonly focusedTextColor = dt.semantic.primary.contrast;
  protected readonly menubarDt: MenubarDesignTokens = {
    root: {
      background: dt.semantic.primary.color700,
    },
    item: {
      focusBackground: this.backgroundColor,
      activeBackground: this.backgroundColor,
      color: this.textColor,
      focusColor: this.focusedTextColor,
      activeColor: this.focusedTextColor,
      icon: {
        focusColor: this.textColor,
        activeColor: this.focusedTextColor,
      },
    },
  };

  constructor() {
    effect(() => {
      const accountManagementUrl = this.authService.accountManagementUrl();
      if (this.authService.authenticated() && accountManagementUrl) {
        this.accountMenuItems = [
          {
            label: 'Settings',
            icon: MaterialSymbol.Settings,
            routerLink: '/settings',
          },
          {
            label: 'Account',
            icon: MaterialSymbol.ManageAccounts,
            url: accountManagementUrl,
          },
          {
            label: 'Logout',
            icon: MaterialSymbol.LogOut,
            command: () => {
              this.authService.logout('');
            },
          },
        ];
      } else {
        this.accountMenuItems = [];
      }
    });
  }

  login() {
    this.authService.login();
  }

  protected toggleSidebar(): void {
    this.layoutService.toggleSidebar();
  }
}
